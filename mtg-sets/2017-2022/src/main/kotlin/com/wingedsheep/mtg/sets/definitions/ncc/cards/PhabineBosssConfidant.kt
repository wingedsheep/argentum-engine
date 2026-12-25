package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhabineBosssConfidant = card("Phabine, Boss's Confidant") {
    manaCost = "{3}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Cat Advisor"
    power = 3
    toughness = 6
    oracleText = "Creature tokens you control have haste.\n" +
        "Parley — At the beginning of combat on your turn, each player reveals the top card of their " +
        "library. For each land card revealed this way, you create a 1/1 green and white Citizen creature " +
        "token. Then creatures you control get +1/+1 until end of turn for each nonland card revealed this " +
        "way. Then each player draws a card."

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.token().youControl()))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(1, Player.Each), revealed = true)
            val (lands, spells) = filterSplit(cards, GameObjectFilter.Land)
            run(Effects.CreateToken(
                power = 1, toughness = 1, count = lands.count,
                colors = setOf(Color.GREEN, Color.WHITE), creatureTypes = setOf("Citizen"),
                imageUri = "https://cards.scryfall.io/normal/front/f/8/f801903a-5db6-4566-ad33-2c1de8ac4287.jpg?1793363573"
            ))
            run(Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl,
                Effects.ModifyStats(spells.count, spells.count, EffectTarget.IterationEntity)
            ))
            run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "9"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0f238f6-3578-4e16-bfd0-2f5a452e46fe.jpg?1783923378"
    }
}
