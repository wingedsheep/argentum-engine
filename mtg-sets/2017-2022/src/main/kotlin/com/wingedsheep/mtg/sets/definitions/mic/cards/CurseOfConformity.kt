package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CurseOfConformity = card("Curse of Conformity") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Nonlegendary creatures enchanted player controls have base power and toughness 3/3 and lose all " +
        "creature types."

    auraTarget = Targets.Player

    val creatures = GroupFilter(GameObjectFilter.Creature.nonlegendary().controlledByEnchantedPlayer())
    staticAbility {
        ability = SetBasePowerToughnessStatic(3, 3, creatures)
    }
    staticAbility {
        ability = TransformPermanent(filter = creatures, clearCreatureSubtypes = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Chris Cold"
        flavorText = "Whether you'll fit in isn't up to you at all."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a88083d-726a-4239-b849-2a4431ef1cd7.jpg?1783925382"
        ruling("2021-09-24", "Creatures with the changeling ability will still lose all creature types even though they don't lose changeling.")
        ruling("2021-09-24", "Effects that modify a creature's power and/or toughness, such as the effect of Titanic Growth, will apply to the affected creatures no matter when they started to take effect. The same is true for any counters that change their power and/or toughness.")
    }
}
