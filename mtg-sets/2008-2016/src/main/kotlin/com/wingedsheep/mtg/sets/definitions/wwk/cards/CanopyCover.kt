package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Canopy Cover — Worldwake #98
 * {1}{G} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature can't be blocked except by creatures with flying or reach.
 * Enchanted creature can't be the target of spells or abilities your opponents control.
 *
 * The untargetability is not hexproof (the card's ruling): it is a rule held by the Aura, so "your
 * opponents" are the *Aura controller's* opponents, whoever controls the creature — a
 * [CardsInZonesCantBeTargeted] lock on the battlefield, scoped to the permanent the Aura is attached
 * to. The lock is evaluated with the Aura as its source, so `attachedToBySource()` names the host.
 */
val CanopyCover = card("Canopy Cover") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't be blocked except by creatures with flying or reach.\n" +
        "Enchanted creature can't be the target of spells or abilities your opponents control."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantBeBlockedExceptBy(
            blockerFilter = GameObjectFilter.Creature.withCardPredicate(
                CardPredicate.Or(listOf(CardPredicate.HasKeyword(Keyword.FLYING), CardPredicate.HasKeyword(Keyword.REACH)))
            ),
            filter = GroupFilter.attachedCreature()
        )
    }

    staticAbility {
        ability = CardsInZonesCantBeTargeted(
            zones = setOf(Zone.BATTLEFIELD),
            filter = GameObjectFilter.Creature.attachedToBySource(),
            sourceController = Player.EachOpponent
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fcc34db-60be-4017-adfa-6bdfacec793f.jpg?1783942046"
        ruling("2013-04-15", "This is not the same as hexproof. If, for example, you target one of your opponent’s creatures, your opponents won’t be able to target their own creature with spells or abilities.")
    }
}
