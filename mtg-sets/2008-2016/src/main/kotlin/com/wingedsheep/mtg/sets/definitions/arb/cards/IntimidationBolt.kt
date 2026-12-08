package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Intimidation Bolt
 * {1}{R}{W}
 * Instant
 * Intimidation Bolt deals 3 damage to target creature. Other creatures can't attack this turn.
 *
 * "Other creatures" is every creature but the target — the caster's own included — as a live group
 * (CR 611.2c): a creature that enters later this turn can't attack either. Only the excluded target
 * is pinned at resolution, so if the bolt kills it, no creature can attack this turn.
 */
val IntimidationBolt = card("Intimidation Bolt") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Instant"
    oracleText = "Intimidation Bolt deals 3 damage to target creature. Other creatures can't attack this turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(3, creature) then
            Effects.CantAttackGroup(GroupFilter.AllCreatures.otherThanTarget())
    }

    metadata {
        ruling(
            "2009-05-01",
            "If the targeted creature has become an illegal target by the time Intimidation Bolt resolves, " +
                "Intimidation Bolt doesn't resolve. Creatures will still be able to attack that turn."
        )
        ruling(
            "2009-05-01",
            "If the targeted creature survives the damage, it can attack this turn, but no other creatures can. " +
                "If the targeted creature is destroyed, no creatures can attack this turn, including creatures " +
                "that enter later on."
        )
        ruling(
            "2009-05-01",
            "For the second part of Intimidation Bolt's effect to do anything, it must be cast before attackers " +
                "are declared."
        )
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "Michael Bruinsma"
        flavorText = "For hours afterward, all they could see was the grisly silhouette of their master, screaming."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17e4fb54-9f31-4d75-b4ab-7b11f745b807.jpg?1783942420"
    }
}
