package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ViperCruelConspirator = card("Viper, Cruel Conspirator") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Assassin Villain"
    power = 2
    toughness = 2
    oracleText = "{B}: Target creature that's attacking alone gets +1/+1 until end of turn.\n" +
        "{B}: Target creature that's attacking alone gains your choice of deathtouch or lifelink until end " +
        "of turn."

    activatedAbility {
        cost = Costs.Mana("{B}")
        val t = target(TargetFilter(GameObjectFilter.Creature.attackingAlone()))
        effect = Effects.ModifyStats(1, 1, t)
    }

    activatedAbility {
        cost = Costs.Mana("{B}")
        val t = target(TargetFilter(GameObjectFilter.Creature.attackingAlone()))
        effect = Effects.ChooseAction(listOf(
            EffectChoice("Deathtouch", Effects.GrantKeyword(Keyword.DEATHTOUCH, t)),
            EffectChoice("Lifelink", Effects.GrantKeyword(Keyword.LIFELINK, t))
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "673"
        artist = "Eglė Mosakaitė"
        flavorText = "\"Before unleashing my master plan, I will pay back those few animals who dared defy me in the past.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a57b64f-2b57-44f3-8d4d-2ff5c5615601.jpg?1783903056"
    }
}
