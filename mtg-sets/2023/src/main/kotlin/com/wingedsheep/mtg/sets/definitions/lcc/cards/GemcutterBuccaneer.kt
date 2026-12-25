package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GemcutterBuccaneer = card("Gemcutter Buccaneer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc Pirate Artificer"
    power = 1
    toughness = 3
    oracleText = "Whenever this creature or another Pirate you control enters, create a tapped Treasure token.\n" +
        "Treasures you control are Equipment in addition to their other types and have \"Equipped creature " +
        "gets +2/+0,\" equip Pirate {1}, and equip {3}."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Pirate")).enters()
        effect = Effects.CreateTreasure(tapped = true)
    }

    staticAbility {
        ability = GrantSubtype("Equipment", GroupFilter(GameObjectFilter.Any.youControl().withSubtype("Treasure")))
    }

    staticAbility {
        ability = GrantStaticAbility(ModifyStats(2, 0, GroupFilter.attachedCreature()), GroupFilter(GameObjectFilter.Any.youControl().withSubtype("Treasure")))
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility.equip(
                ManaCost.parse("{1}"),
                quality = "Pirate",
                targetFilter = TargetFilter(GameObjectFilter.Creature.youControl().withSubtype("Pirate"))
            ),
            filter = GroupFilter(GameObjectFilter.Any.youControl().withSubtype("Treasure"))
        )
    }

    staticAbility {
        ability = GrantActivatedAbility(ActivatedAbility.equip(ManaCost.parse("{3}")), GroupFilter(GameObjectFilter.Any.youControl().withSubtype("Treasure")))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90a9cab7-fc1a-4311-ae6a-5fd53208c0e3.jpg?1783913918"
    }
}
