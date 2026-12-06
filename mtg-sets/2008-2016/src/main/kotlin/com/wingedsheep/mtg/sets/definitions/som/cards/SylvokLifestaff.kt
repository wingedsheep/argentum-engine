package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Sylvok Lifestaff — Scars of Mirrodin #209 (canonical printing)
 * {1} · Artifact — Equipment
 *
 * Equipped creature gets +1/+0.
 * Whenever equipped creature dies, you gain 3 life.
 * Equip {1}
 */
val SylvokLifestaff = card("Sylvok Lifestaff") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+0.\nWhenever equipped creature dies, you gain 3 life.\nEquip {1}"

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.GainLife(3)
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "209"
        artist = "Martina Pilcerova"
        flavorText = "The druid's lifestaff connects her to generations of bygone Sylvok."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abbc5ae5-8e8b-4106-844f-2d49d2a51ed9.jpg?1783941695"
    }
}
