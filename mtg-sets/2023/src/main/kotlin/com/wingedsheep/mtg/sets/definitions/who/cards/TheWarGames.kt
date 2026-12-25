package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheWarGames = card("The War Games") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after IV.)\n" +
        "I — Each player creates three tapped 1/1 white Warrior creature tokens. The tokens are goaded for " +
        "as long as this Saga remains on the battlefield.\n" +
        "II, III — Put a +1/+1 counter on each Warrior creature.\n" +
        "IV — You may exile a nontoken creature you control. When you do, exile all Warriors."

    sagaChapter(1) {
        effect = Effects.ForEachPlayer(Player.Each, Effects.CreateToken(
            power = 1, toughness = 1, count = 3,
            creatureTypes = setOf("Warrior"),
            colors = setOf(Color.WHITE),
            tapped = true,
            imageUri = "https://cards.scryfall.io/normal/front/1/b/1b566e0d-5680-4b06-8360-b722beedef2e.jpg?1783914706"
        ) then Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.GrantStaticAbility(Goaded(filter = GroupFilter.source()), EffectTarget.IterationEntity, Duration.WhileSourceOnBattlefield(), gainsAbility = false)))
    }

    sagaChapter(2) {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.withSubtype("Warrior")), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    sagaChapter(3) {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.withSubtype("Warrior")), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    sagaChapter(4) {
        effect = Effects.Pipeline {
            val cost = chooseUpTo(1, gather(GameObjectFilter.Creature.youControl().nontoken()), useTargetingUI = true)
            ifNotEmpty(cost) {
                exile(cost)
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    effect = Effects.Pipeline { exile(gather(GameObjectFilter.Permanent.withSubtype("Warrior"))) }
                })
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Bartek Fedyczak"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/0662fee0-a6bc-4a1c-8a0f-6e7efc6b8a21.jpg?1783914678"
    }
}
