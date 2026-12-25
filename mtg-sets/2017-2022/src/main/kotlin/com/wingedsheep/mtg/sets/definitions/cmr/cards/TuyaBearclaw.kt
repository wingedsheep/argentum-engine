package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TuyaBearclaw = card("Tuya Bearclaw") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 2
    toughness = 2
    oracleText = "Whenever Tuya Bearclaw attacks, it gets +X/+X until end of turn, where X is the greatest power " +
        "among other creatures you control."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val bonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature, excludeSelf = true).maxPower()
        effect = Effects.ModifyStats(bonus, bonus, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "292"
        artist = "Lius Lasahido"
        flavorText = "\"Send in your cavalry! Diaglu loves horsemeat.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8cf6b42f-8eb7-4b40-a4e6-8775ee208f7e.jpg?1783928767"
        ruling("2020-11-10", "The value of X is calculated as Tuya Bearclaw's ability resolves. If you control no other creatures at that time or if the greatest power among other creatures you control is 0 or less, X will be 0.")
        ruling("2020-11-10", "Once the ability resolves and the bonus is applied, that bonus won't change, even if the greatest power among other creatures you control does.")
    }
}
