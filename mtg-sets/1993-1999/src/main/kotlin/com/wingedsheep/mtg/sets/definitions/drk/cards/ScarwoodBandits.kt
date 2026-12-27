package com.wingedsheep.mtg.sets.definitions.drk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Scarwood Bandits
 * {2}{G}{G}
 * Creature — Human Rogue
 * 2/2
 * Forestwalk
 * {2}{G}, {T}: Unless an opponent pays {2}, gain control of target artifact for as long as this
 * creature remains on the battlefield.
 *
 * A ransom rather than an outright theft: each opponent in turn order may pay the {2}, and the
 * artifact is stolen only if they all decline. The control effect is bounded by
 * [Duration.WhileSourceOnBattlefield], so killing the Bandits gives the artifact straight back —
 * which is what makes the {2} a real decision rather than a formality.
 *
 * The artifact is targeted when the ability is activated; the payment question comes at resolution,
 * so an opponent can also just remove the Bandits in response and never be asked.
 */
val ScarwoodBandits = card("Scarwood Bandits") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 2
    oracleText = "Forestwalk (This creature can't be blocked as long as defending player controls " +
        "a Forest.)\n" +
        "{2}{G}, {T}: Unless an opponent pays {2}, gain control of target artifact for as long as " +
        "this creature remains on the battlefield."

    keywords(Keyword.FORESTWALK)

    activatedAbility {
        val artifact = target(TargetFilter.Artifact)
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.Tap)
        effect = Effects.UnlessAnyPlayerPays(
            cost = Costs.pay.Mana("{2}"),
            effect = Effects.GainControl(
                artifact,
                Duration.WhileSourceOnBattlefield("this creature"),
            ),
            eligiblePlayers = Player.EachOpponent,
            // The question goes to the victim, so it can't be phrased from the thief's side. The
            // generated text is `GainControlEffect`'s own words — "gain control of target for as
            // long as this creature remains on the battlefield" — which offers the opponent the
            // theft they are the subject of, and leaves both placeholders unresolved.
            consequenceDescription = "Scarwood Bandits' controller gains control of that artifact " +
                "for as long as Scarwood Bandits remains on the battlefield",
        )
        description = "{2}{G}, {T}: Unless an opponent pays {2}, gain control of target artifact " +
            "for as long as this creature remains on the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46b762a7-a774-4cb4-8ecf-dd6486a066c3.jpg?1783947930"
    }
}
