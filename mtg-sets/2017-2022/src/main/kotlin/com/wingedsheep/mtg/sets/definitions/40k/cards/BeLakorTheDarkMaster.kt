package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BeLakorTheDarkMaster = card("Be'lakor, the Dark Master") {
    manaCost = "{3}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Demon Noble"
    power = 6
    toughness = 5
    oracleText = "Flying\n" +
        "Prince of Chaos — When Be'lakor enters, you draw X cards and you lose X life, where X is the " +
        "number of Demons you control.\n" +
        "Lord of Torment — Whenever another Demon you control enters, it deals damage equal to its power " +
        "to any target."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.youControl().withSubtype("Demon")).count()) then Effects.LoseLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.youControl().withSubtype("Demon")).count(), EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().withSubtype("Demon")).enters()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.TriggeringEntity), t, damageSource = EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62b6ecb2-ac7e-4528-b53c-2cb4f1e38349.jpg?1783920950"
        ruling("2022-10-07", "The number of Demons you control is counted only as Be'lakor, the Dark Master's ability resolves. If Be'lakor is still on the battlefield, it will count itself.")
    }
}
