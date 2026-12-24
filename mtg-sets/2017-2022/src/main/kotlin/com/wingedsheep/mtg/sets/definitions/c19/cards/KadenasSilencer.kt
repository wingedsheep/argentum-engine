package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KadenasSilencer = card("Kadena's Silencer") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Snake Wizard"
    power = 2
    toughness = 1
    oracleText = "When this creature is turned face up, counter all abilities your opponents control.\n" +
        "Megamorph {1}{U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any " +
        "time for its megamorph cost and put a +1/+1 counter on it.)"

    morph = "{1}{U}"
    morphFaceUpEffect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)

    triggeredAbility {
        trigger = Triggers.self.turnedFaceUp()
        effect = Effects.CounterAllOpponentStackObjects(spells = false)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Torstein Nordstrand"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfe101fc-0c3d-461b-8c46-bb1bef97e739.jpg?1783932813"
        ruling("2019-08-23", "Triggered abilities use the word \"when,\" \"whenever,\" or \"at.\" They're often written as \"[Trigger condition], [effect].\" Some keyword abilities (such as madness's ability to cast the exiled card) are triggered abilities and will have \"when,\" \"whenever,\" or \"at\" in their reminder text.")
        ruling("2019-08-23", "Kadena's Silencer counters only activated and triggered abilities already on the stack. It doesn't prevent abilities from being activated or from triggering later in the turn, and it has no effect on static abilities.")
        ruling("2019-08-23", "Activated abilities are written in the form \"[Cost]: [Effect].\" Some keyword abilities (such as equip) are activated abilities and will have colons in their reminder texts. Notably, turning a creature face up is not an activated ability.")
        ruling("2019-08-23", "If you counter a delayed triggered ability that triggered at the beginning of the \"next\" occurrence of a specified step or phase, that ability won't trigger again the following time that phase or step occurs.")
        ruling("2019-08-23", "Abilities that create replacement effects, such as a permanent entering the battlefield tapped or with counters on it, can't be countered. Abilities that apply \"as [this creature] enters the battlefield\" are also replacement effects and can't be countered.")
        ruling("2019-08-23", "Kadena's Silencer can't counter an activated or triggered mana ability. An activated mana ability is one that could add mana as it resolves, doesn't have a target, and isn't a loyalty ability. A triggered mana ability is one that could add mana as it resolves and triggers on an activated mana ability.")
    }
}
