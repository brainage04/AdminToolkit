package io.github.brainage04.brainageserverutils.enchantment;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class MaxEnchantment {
    private MaxEnchantment() {}

    public record Conflict(
            Holder.Reference<Enchantment> skipped,
            Holder.Reference<Enchantment> chosen,
            boolean decided) {}

    public record Result(
            List<Holder.Reference<Enchantment>> applied,
            List<Conflict> conflicts,
            List<Holder.Reference<Enchantment>> inapplicable) {}

    private record Rank(int ranking, int position) {}

    public static Result apply(
            final ItemStack stack,
            final HolderLookup.RegistryLookup<Enchantment> enchantments,
            final List<List<Identifier>> rankings,
            final List<Holder.Reference<Enchantment>> preferred) {
        final Map<Identifier, Rank> ranks = new HashMap<>();
        for (int ranking = 0; ranking < rankings.size(); ranking++) {
            final List<Identifier> entries = rankings.get(ranking);
            for (int position = 0; position < entries.size(); position++) {
                ranks.putIfAbsent(entries.get(position), new Rank(ranking, position));
            }
        }
        final List<Identifier> preferredIds =
                preferred.stream().map(holder -> holder.key().identifier()).toList();

        final Comparator<Holder.Reference<Enchantment>> order =
                Comparator.comparingInt(
                                (Holder.Reference<Enchantment> holder) ->
                                        tier(holder, preferredIds, ranks))
                        .thenComparingInt(holder -> position(holder, preferredIds, ranks))
                        .thenComparingInt(holder -> ranking(holder, ranks))
                        .thenComparing(holder -> holder.key().identifier().toString());

        final List<Holder.Reference<Enchantment>> candidates =
                enchantments
                        .listElements()
                        .filter(holder -> holder.value().canEnchant(stack))
                        .filter(
                                holder ->
                                        !holder.is(EnchantmentTags.CURSE)
                                                || preferredIds.contains(holder.key().identifier()))
                        .sorted(order)
                        .toList();

        final List<Holder.Reference<Enchantment>> applied = new ArrayList<>();
        final List<Conflict> conflicts = new ArrayList<>();
        for (Holder.Reference<Enchantment> candidate : candidates) {
            Holder.Reference<Enchantment> blocker = null;
            for (Holder.Reference<Enchantment> chosen : applied) {
                if (!Enchantment.areCompatible(candidate, chosen)) {
                    blocker = chosen;
                    break;
                }
            }
            if (blocker == null) {
                applied.add(candidate);
            } else {
                conflicts.add(
                        new Conflict(
                                candidate,
                                blocker,
                                decided(candidate, blocker, preferredIds, ranks)));
            }
        }

        if (!applied.isEmpty()) {
            final ItemEnchantments.Mutable result =
                    new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            for (Holder<Enchantment> enchantment : applied) {
                result.set(enchantment, enchantment.value().getMaxLevel());
            }
            EnchantmentHelper.setEnchantments(stack, result.toImmutable());
        }

        final List<Holder.Reference<Enchantment>> inapplicable =
                preferred.stream().filter(holder -> !holder.value().canEnchant(stack)).toList();
        return new Result(List.copyOf(applied), List.copyOf(conflicts), inapplicable);
    }

    private static int tier(
            final Holder.Reference<Enchantment> holder,
            final List<Identifier> preferredIds,
            final Map<Identifier, Rank> ranks) {
        final Identifier id = holder.key().identifier();
        if (preferredIds.contains(id)) {
            return 0;
        }
        return ranks.containsKey(id) ? 1 : 2;
    }

    private static int position(
            final Holder.Reference<Enchantment> holder,
            final List<Identifier> preferredIds,
            final Map<Identifier, Rank> ranks) {
        final Identifier id = holder.key().identifier();
        final int preferredIndex = preferredIds.indexOf(id);
        if (preferredIndex >= 0) {
            return preferredIndex;
        }
        final Rank rank = ranks.get(id);
        return rank == null ? 0 : rank.position();
    }

    private static int ranking(
            final Holder.Reference<Enchantment> holder, final Map<Identifier, Rank> ranks) {
        final Rank rank = ranks.get(holder.key().identifier());
        return rank == null ? 0 : rank.ranking();
    }

    private static boolean decided(
            final Holder.Reference<Enchantment> skipped,
            final Holder.Reference<Enchantment> chosen,
            final List<Identifier> preferredIds,
            final Map<Identifier, Rank> ranks) {
        if (preferredIds.contains(chosen.key().identifier())) {
            return true;
        }
        final Rank skippedRank = ranks.get(skipped.key().identifier());
        final Rank chosenRank = ranks.get(chosen.key().identifier());
        return skippedRank != null
                && chosenRank != null
                && skippedRank.ranking() == chosenRank.ranking();
    }
}
