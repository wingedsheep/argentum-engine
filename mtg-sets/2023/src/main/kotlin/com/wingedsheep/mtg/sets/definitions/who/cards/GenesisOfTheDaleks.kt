package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GenesisOfTheDaleks = card("Genesis of the Daleks") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after IV.)\n" +
        "I, II, III — Create a 3/3 black Dalek artifact creature token with menace for each lore counter " +
        "on Genesis of the Daleks.\n" +
        "IV — Target opponent faces a villainous choice — Destroy all Dalek creatures and each of your " +
        "opponents loses life equal to the total power of Daleks that died this turn, or destroy all " +
        "non-Dalek creatures."

    sagaChapter(1) {
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = DynamicAmounts.countersOnSelf(CounterType.LORE),
            creatureTypes = setOf("Dalek"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/8/f/8fde90b3-cd39-4ac5-b326-9ecc3d7d0d04.jpg?1783914705"
        )
    }

    sagaChapter(2) {
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = DynamicAmounts.countersOnSelf(CounterType.LORE),
            creatureTypes = setOf("Dalek"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/8/f/8fde90b3-cd39-4ac5-b326-9ecc3d7d0d04.jpg?1783914705"
        )
    }

    sagaChapter(3) {
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = DynamicAmounts.countersOnSelf(CounterType.LORE),
            creatureTypes = setOf("Dalek"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/8/f/8fde90b3-cd39-4ac5-b326-9ecc3d7d0d04.jpg?1783914705"
        )
    }

    sagaChapter(4) {
        val t = target(Targets.Opponent)
        effect = Effects.VillainousChoice(
            listOf(
                EffectChoice(
                    "Destroy all Daleks and lose life equal to the total power of Daleks that died this turn",
                    Effects.DestroyAll(GameObjectFilter.Creature.withSubtype("Dalek")) then
                        Effects.LoseLife(DynamicAmounts.totalPowerOfCreaturesDiedThisTurn(GameObjectFilter.Creature.withSubtype("Dalek")), EffectTarget.PlayerRef(Player.EachOpponent))
                ),
                EffectChoice("Destroy all non-Dalek creatures", Effects.DestroyAll(GameObjectFilter.Creature.notSubtype(Subtype("Dalek"))))
            ),
            player = t
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Dominik Mayer"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6ce10eb6-9718-4739-a796-da33d823a463.jpg?1783914657"
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
    }
}
