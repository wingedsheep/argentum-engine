package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SigardasVanguard = card("Sigarda's Vanguard") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Flying\n" +
        "Whenever this creature enters or attacks, choose any number of creatures with different powers. " +
        "Those creatures gain double strike until end of turn."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Pipeline {
            val creatures = chooseAnyNumber(
                gather(GameObjectFilter.Creature),
                restrictions = listOf(SelectionRestriction.OnePerPower),
                prompt = "Choose any number of creatures with different powers to gain double strike"
            )
            run(Effects.ForEachInCollection(creatures, Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Martina Fačková"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d81da23b-b0c1-4e28-ab87-2aaac9b12bb3.jpg?1783925382"
        ruling("2021-09-24", "No creatures are targeted by Sigarda's Vanguard's ability. The set of creatures is chosen as the ability resolves. You may choose a single creature as a valid set. If you do, that creature will gain double strike until end of turn.")
        ruling("2021-09-24", "A set of creatures has different powers if every creature's power is a different value. For example, a 1/1 creature, a 2/1 creature, and a 3/1 creature all have different powers.")
    }
}
