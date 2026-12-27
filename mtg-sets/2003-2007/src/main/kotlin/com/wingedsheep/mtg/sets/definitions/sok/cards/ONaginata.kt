package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EquipmentAttachRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ONaginata = card("O-Naginata") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "This Equipment can be attached only to a creature with power 3 or greater.\n" +
        "Equipped creature gets +3/+0 and has trample.\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = EquipmentAttachRestriction(GameObjectFilter.Creature.powerAtLeast(3))
    }

    staticAbility {
        ability = ModifyStats(3, 0)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.attachedCreature())
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "157"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24a353d5-d3b1-4ec1-8f2e-792f1bc79c96.jpg?1783944132"
        ruling("2020-08-07", "O-Naginata can become attached to a creature only if that creature's power is 3 or greater before O-Naginata is attached to it.")
        ruling("2020-08-07", "O-Naginata's equip ability can target any creature you control—but if the creature's power is 2 or less, it won't become attached as it resolves.")
        ruling("2020-08-07", "O-Naginata becomes unattached if the equipped creature's power is reduced so that its power is 2 or less, including the +3/+0 from O-Naginata's effect, as state-based actions are checked.")
    }
}
