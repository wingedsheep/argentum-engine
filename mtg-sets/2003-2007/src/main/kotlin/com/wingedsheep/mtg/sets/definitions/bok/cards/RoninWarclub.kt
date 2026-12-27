package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RoninWarclub = card("Ronin Warclub") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+1.\n" +
        "Whenever a creature you control enters, attach this Equipment to that creature.\n" +
        "Equip {5} ({5}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(2, 1)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.AttachEquipment(EffectTarget.TriggeringEntity)
    }

    equipAbility("{5}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "158"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46ad31cd-38dc-4fd3-b9e4-8988f4898719.jpg?1783944176"
        ruling("2005-02-01", "The triggered ability can attach Ronin Warclub to an untargetable creature because the ability doesn't target.")
        ruling("2005-02-01", "The triggered ability won't attach Ronin Warclub to a creature that can't be equipped (such as Goblin Brawler).")
    }
}
