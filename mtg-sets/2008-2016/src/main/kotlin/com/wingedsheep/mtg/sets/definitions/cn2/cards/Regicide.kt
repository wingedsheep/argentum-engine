package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Regicide = card("Regicide") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Reveal this card as you draft it. The player to your right chooses a color, you choose another color, then the player to your left chooses a third color.\n" +
        "Destroy target creature that's one or more of the colors chosen as you drafted cards named Regicide."

    draftAbility = DraftAbility.REGICIDE

    spell {
        val creature = target(TargetFilter.Creature.inDraftRecord(DraftAbility.REGICIDE, DraftField.COLOR))
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Chris Rallis"
        flavorText = "\"You're done!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07f56287-91e0-418f-8b57-35c6c30cee33.jpg?1783937351"
        ruling("2016-08-23", "Regicide can't target colorless creatures.")
        ruling("2016-08-23", "If a card would allow you to cast a Regicide but you didn't draft one, you won't be able to cast it because you won't be able to choose a legal target.")
        ruling("2016-08-23", "The target creature can be colors that weren't chosen as long as it's also one or more colors that were. For example, if the chosen colors were red, white, and green, Regicide could target a creature that's white and black.")
        ruling("2016-08-23", "If you copy or gain control of a Regicide that's already on the stack but you didn't draft one, you won't be able to choose a new target and Regicide won't resolve as it tries to resolve. The target creature won't be destroyed. On the other hand, if you did draft a Regicide, use the set of colors chosen as you drafted cards named Regicide when choosing a new target (if applicable) or determining if the resolving Regicide's target is legal.")
        ruling("2016-08-23", "If you draft another Regicide, any additional colors chosen will count for each Regicide you've drafted.")
        ruling("2016-08-23", "The three chosen colors must be different from one another.")
    }
}
