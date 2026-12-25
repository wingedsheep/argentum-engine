package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NiveaBelovedBattlemage = card("Nivea, Beloved Battlemage") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Wizard Warrior"
    power = 3
    toughness = 1
    oracleText = "Whenever a creature you control becomes blocked, you may untap it and remove it from combat.\n" +
        "{5}{W}{W}{W}, Sacrifice Nivea: Create an Akroma, Angel of Wrath token. (She's a {5}{W}{W}{W} " +
        "legendary 6/6 Angel creature with flying, first strike, vigilance, trample, haste, and protection " +
        "from black and from red.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).becomesBlocked()
        effect = Effects.May(Effects.Untap(EffectTarget.TriggeringEntity) then Effects.RemoveFromCombat(EffectTarget.TriggeringEntity))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}{W}{W}{W}"), Costs.SacrificeSelf)
        effect = Effects.CreatePredefinedToken("Akroma, Angel of Wrath")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Winona Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a845742-a20d-4332-aaa8-d6cd2d5f482b.jpg?1792739672"
    }
}
