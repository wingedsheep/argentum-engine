package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Khalni Gem
 * {4}
 * Artifact
 * When this artifact enters, return two lands you control to their owner's hand.
 * {T}: Add two mana of any one color.
 *
 * The bounce doesn't target: the lands are chosen as the trigger resolves (Gather → Select → Move).
 * With fewer than two lands, every land you control is returned.
 */
val KhalniGem = card("Khalni Gem") {
    manaCost = "{4}"
    typeLine = "Artifact"
    oracleText = "When this artifact enters, return two lands you control to their owner's hand.\n" +
        "{T}: Add two mana of any one color."

    triggeredAbility {
        trigger = Triggers.self.enters()
        description = "When this artifact enters, return two lands you control to their owner's hand."
        effect = Effects.Pipeline {
            val lands = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Land,
                    player = Player.You,
                )
            )
            val bounced = chooseExactly(
                2,
                from = lands,
                prompt = "Return two lands you control to their owner's hand",
                useTargetingUI = true
            )
            toHand(bounced)
        }
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(2)
        manaAbility = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "205"
        artist = "Franz Vohwinkel"
        flavorText = "A fragment of ancient power lost in the heart of Ora Ondar."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b5f6b2b-8d98-4609-b991-a69523b5a07d.jpg?1783942126"
        ruling(
            "2009-10-01",
            "If you don't control any lands by the time Khalni Gem's triggered ability resolves, nothing happens. " +
                "If you control just one, you'll have to return it to its owner's hand. Khalni Gem isn't affected in either case."
        )
    }
}
