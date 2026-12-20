package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

/**
 * Dementia Sliver
 * {3}{U}{B}
 * Creature — Sliver
 * 3/3
 * All Slivers have "{T}: Choose a card name. Target opponent reveals a card at random from their
 * hand. If that card has the chosen name, that player discards it. Activate only during your turn."
 *
 * "All Slivers" is every Sliver *permanent*, whoever controls it; "your turn" and "target opponent"
 * are read from the player activating the granted ability. The name is chosen on resolution, before
 * the random reveal (the Nebuchadnezzar shape with a single card).
 */
val DementiaSliver = card("Dementia Sliver") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "All Slivers have \"{T}: Choose a card name. Target opponent reveals a card at " +
        "random from their hand. If that card has the chosen name, that player discards it. " +
        "Activate only during your turn.\""

    staticAbility {
        val victim = EffectTarget.BoundVariable("target")
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                cost = Costs.Tap,
                effect = Effects.Pipeline {
                    val chosenName = chooseCardName()
                    val hand = gather(CardSource.FromZone(Zone.HAND, victim.asPlayer))
                    val revealed = chooseRandom(1, from = hand)
                    reveal(revealed)
                    val match = selectAll(
                        from = revealed,
                        filter = GameObjectFilter.Any.namedFromVariable(chosenName)
                    )
                    discard(match, victim.asPlayer)
                },
                targetRequirements = listOf(TargetOpponent(id = "target")),
                restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn),
                descriptionOverride = "{T}: Choose a card name. Target opponent reveals a card at " +
                    "random from their hand. If that card has the chosen name, that player " +
                    "discards it. Activate only during your turn."
            ),
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "236"
        artist = "Una Fricker"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/955028d2-33df-4295-8ee3-572e5979b04c.jpg?1783943203"
        ruling(
            "2013-07-01",
            "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit."
        )
        ruling(
            "2013-07-01",
            "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures."
        )
    }
}
