package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Autumn's Veil
 * {G}
 * Instant
 *
 * Spells you control can't be countered by blue or black spells this turn, and creatures you
 * control can't be the targets of blue or black spells this turn.
 *
 * Both halves change the rules rather than granting abilities (the card's rulings), so they reach
 * spells and creatures you control later that turn: the counter half is a player-scoped
 * "can't be countered by blue or black spells" grant, the targeting half a
 * [CardsInZonesCantBeTargeted] lock granted to the caster for the turn (the Display of Dominance
 * shape, here binding every player's spells, yours included). Neither stops abilities.
 */
val AutumnsVeil = card("Autumn's Veil") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Spells you control can't be countered by blue or black spells this turn, and creatures " +
        "you control can't be the targets of blue or black spells this turn."

    spell {
        val blueOrBlack = GameObjectFilter.Any.withAnyColor(Color.BLUE, Color.BLACK)
        effect = Effects.GrantSpellsCantBeCountered(
            spellFilter = GameObjectFilter.Any,
            counteredBy = blueOrBlack
        ) then Effects.GrantStaticAbility(
            CardsInZonesCantBeTargeted(
                zones = setOf(Zone.BATTLEFIELD),
                filter = GameObjectFilter.Creature.youControl(),
                sourceController = Player.Each,
                spellFilter = blueOrBlack
            ),
            EffectTarget.Controller
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "162"
        artist = "Kekai Kotaki"
        flavorText = "The rustling of leaves and a passing shadow are a dryad's only trace."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e354ce5-b4c1-4a9c-99d1-7624301b594b.jpg?1783941801"

        ruling("2010-08-15", "After Autumn's Veil resolves, no new blue or black spell may be cast that turn targeting a creature you control.")
        ruling("2010-08-15", "Autumn's Veil itself may be countered by blue or black spells. Its effect doesn't apply until after it resolves.")
        ruling("2010-08-15", "After Autumn's Veil resolves, any spell you control that turn can still be targeted by spells that try to counter it (such as Cancel), regardless of their color. If those spells are blue or black at the time they would resolve, they will resolve, but the part of their effect that would counter the spell you control simply won't do anything. Any other effects those spells have will work as normal.")
        ruling("2010-08-15", "Autumn's Veil affects any spells and creatures you happen to control at any point during the rest of the turn, not just spells and creatures you control as it resolves. That's because it doesn't grant an ability to those spells or creatures; rather, it affects the game rules and states something that's now true about those spells and creatures.")
        ruling("2010-08-15", "Autumn's Veil has no effect on abilities. After it resolves, spells you control may be countered by abilities from blue or black sources, and creatures you control may be targeted by abilities from blue or black sources.")
    }
}
