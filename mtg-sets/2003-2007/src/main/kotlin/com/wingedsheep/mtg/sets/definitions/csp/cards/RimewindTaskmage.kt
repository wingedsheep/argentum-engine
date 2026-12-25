package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RimewindTaskmage = card("Rimewind Taskmage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{1}, {T}: You may tap or untap target permanent. Activate only if you control four or more snow permanents."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.May(
            Effects.ChooseAction(
                listOf(
                    EffectChoice("Tap it", Effects.Tap(permanent)),
                    EffectChoice("Untap it", Effects.Untap(permanent))
                )
            ),
            descriptionOverride = "You may tap or untap that permanent"
        )
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControlAtLeast(4, GameObjectFilter.Permanent.snow())
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Ron Spears"
        flavorText = "\"Find solace in the sun? Burning, blinding, laying secrets bare? No, solace is found under the blanket of cold.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9cdc06e-1458-4b19-a272-28a3d0453643.jpg?1783943356"
    }
}
