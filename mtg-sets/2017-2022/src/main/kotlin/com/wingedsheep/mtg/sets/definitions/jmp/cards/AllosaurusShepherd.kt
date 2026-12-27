package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCantBeCountered
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AllosaurusShepherd = card("Allosaurus Shepherd") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    power = 1
    toughness = 1
    oracleText = "This spell can't be countered.\n" +
        "Green spells you control can't be countered.\n" +
        "{4}{G}{G}: Until end of turn, each Elf creature you control has base power and toughness 5/5 and becomes a Dinosaur in addition to its other creature types."

    cantBeCountered = true

    staticAbility {
        ability = GrantCantBeCountered(filter = GameObjectFilter.Any.withColor(Color.GREEN).youControl())
    }

    activatedAbility {
        cost = Costs.Mana("{4}{G}{G}")
        val elves = GameObjectFilter.Creature.withSubtype("Elf").youControl()
        effect = Effects.ForEachInGroup(GroupFilter(elves)) { elf ->
            Effects.SetBasePowerAndToughness(5, 5, elf) then
                Effects.AddCreatureType("Dinosaur", elf, Duration.EndOfTurn)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "28"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0ee4a931-5d61-49ba-affc-f022263938ca.jpg?1783930500"
        ruling("2020-06-23", "Effects that modify an affected creature's power or toughness without setting it will apply no matter when they started to take effect. The same is true for counters that change the creature's power or toughness.")
        ruling("2020-06-23", "A spell or ability that counters spells can still target spells that can't be countered. When that spell or ability resolves, the uncounterable spell won't be countered, but any additional effects of the countering spell or ability will still happen.")
        ruling("2020-06-23", "Allosaurus Shepherd's last ability overwrites all previous effects that set the affected creatures' power and/or toughness to specific values. Other effects that set these characteristics to specific values that start to apply after the ability resolves will overwrite that part of the effect.")
        ruling("2020-06-23", "The affected creatures don't lose any abilities when they become Dinosaurs.")
    }
}
