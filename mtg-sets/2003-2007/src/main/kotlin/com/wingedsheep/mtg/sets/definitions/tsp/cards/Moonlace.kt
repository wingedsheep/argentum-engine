package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.TargetSpellOrPermanent

/**
 * Moonlace — Time Spiral #68
 * {U} · Instant · Rare
 *
 * Target spell or permanent becomes colorless.
 *
 * The lace shape (Chaoslace, Purelace): a Layer-5 color-setting floating effect with no duration,
 * here to the empty color set. A permanent spell keeps the effect as it resolves, so the
 * permanent it becomes enters colorless and stays that way until it leaves the battlefield.
 */
val Moonlace = card("Moonlace") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target spell or permanent becomes colorless."

    spell {
        val subject = target(TargetSpellOrPermanent())
        effect = Effects.ChangeColor(subject, emptySet(), Duration.Permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Mike Dringenberg"
        flavorText = "Once a vision of constancy in the sky, the moon had long been hidden from view by the " +
            "haze that chokes the heavens. The very sight of it had become a sign that change was in the air."
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c781cc80-5f57-4677-a9da-3523191cc7c6.jpg?1783943242"
        ruling("2006-09-25", "Moonlace's effect doesn't wear off.")
        ruling(
            "2006-09-25",
            "If Moonlace is cast on a spell that becomes a permanent (a creature spell, an artifact spell, " +
                "or an enchantment spell), the permanent will enter colorless and will remain colorless until " +
                "it leaves the battlefield (or until another effect changes its color).",
        )
    }
}
