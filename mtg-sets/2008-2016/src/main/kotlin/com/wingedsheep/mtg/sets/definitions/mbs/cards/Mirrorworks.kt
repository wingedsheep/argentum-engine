package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mirrorworks
 * {5}
 * Artifact
 * Whenever another nontoken artifact you control enters, you may pay {2}. If you do, create a
 * token that's a copy of that artifact.
 *
 * The Replication Specialist shape with "another": the {2} is asked as the trigger resolves
 * (`MayPay`), and "that artifact" is the triggering entity — if it has already left the
 * battlefield, the copy uses its last-known copiable values (2011-06-01 ruling).
 */
val Mirrorworks = card("Mirrorworks") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever another nontoken artifact you control enters, you may pay {2}. " +
        "If you do, create a token that's a copy of that artifact."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Artifact.nontoken().youControl()).enters()
        effect = Effects.MayPay(
            ManaCost.parse("{2}"),
            Effects.CreateTokenCopyOfTarget(target = EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "John Avon"
        flavorText = "The faces of Geth's corpse-dredgers are disturbingly similar."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cade6dde-1edf-44b8-a37e-a22f9207db51.jpg?1783941367"
        ruling("2011-06-01", "Each time the ability triggers, you can pay {2} only one time to get one token.")
        ruling(
            "2011-06-01",
            "If the artifact that caused Mirrorworks's ability to trigger has already left the battlefield by " +
                "the time the ability resolves, you can still pay {2}. If you do, you'll still put a token onto " +
                "the battlefield. That token has the copiable values of the characteristics of that nontoken " +
                "artifact as it last existed on the battlefield."
        )
    }
}
