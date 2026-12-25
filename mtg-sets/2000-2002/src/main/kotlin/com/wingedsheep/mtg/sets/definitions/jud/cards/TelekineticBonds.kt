package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TelekineticBonds = card("Telekinetic Bonds") {
    manaCost = "{2}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a player discards a card, you may pay {1}{U}. If you do, you may tap or untap target permanent."

    triggeredAbility {
        trigger = Triggers.anyPlayer.discards()
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}{U}"),
            then = Effects.ChooseAction(
                listOf(
                    EffectChoice("Tap it", Effects.Tap(permanent)),
                    EffectChoice("Untap it", Effects.Untap(permanent)),
                    EffectChoice("Leave it unchanged", Effects.Nothing),
                )
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d68fad1d-a517-433a-b939-d0635e8f5535.jpg"
    }
}
