package com.wingedsheep.mtg.sets.definitions.arc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sorcerer's Strongbox — Archenemy #116 (earliest printing; reprinted in Magic 2011)
 * {4} · Artifact
 *
 * {2}, {T}: Flip a coin. If you win the flip, sacrifice this artifact and draw three cards.
 *
 * The won branch of [Effects.FlipCoin] sacrifices the source and then draws. Per the ruling, if you no
 * longer control the Strongbox when you win, [SacrificeSelfEffect] is a no-op and you still draw three.
 */
val SorcerersStrongbox = card("Sorcerer's Strongbox") {
    manaCost = "{4}"
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Flip a coin. If you win the flip, sacrifice this artifact and draw three cards."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.FlipCoin(
            wonEffect = SacrificeSelfEffect then Effects.DrawCards(3, EffectTarget.PlayerRef(Player.You)),
        )
        description = "{2}, {T}: Flip a coin. If you win the flip, sacrifice this artifact and draw three cards."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "116"
        artist = "Chuck Lukacs"
        flavorText = "Simun the Quiet filled the chest with his most precious thoughts. But in a fit of " +
            "paranoia, he locked up the memory of where he hid the key."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09379286-54c1-432a-bb3f-00ad56273977.jpg?1783941890"
        ruling("2010-08-15", "If you lose the flip, nothing happens.")
        ruling(
            "2010-08-15",
            "If you no longer control Sorcerer's Strongbox by the time you win the flip, you won't be able " +
                "to sacrifice it. You'll still draw three cards, though.",
        )
    }
}
