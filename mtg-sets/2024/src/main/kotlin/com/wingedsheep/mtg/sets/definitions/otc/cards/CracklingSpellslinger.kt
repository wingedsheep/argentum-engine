package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CracklingSpellslinger = card("Crackling Spellslinger") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters, if you cast it, the next instant or sorcery spell you cast this turn " +
        "has storm. (When you cast that spell, copy it for each spell cast before it this turn. You may " +
        "choose new targets for the copies.)"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt()
        effect = Effects.GrantNextSpellKeyword(Keyword.STORM, GameObjectFilter.InstantOrSorcery)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Marta Nael"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa735e13-f784-4174-91fc-3751aaa559d1.jpg?1783911966"
        ruling("2024-04-12", "Crackling Spellslinger’s second ability triggers if you cast it from any zone. It doesn’t trigger if you put Crackling Spellslinger onto the battlefield without casting it.")
        ruling("2024-04-12", "The copies of a spell with storm created by its storm ability are put directly onto the stack. They aren’t cast and won’t be counted by other spells with storm cast later in the turn.")
        ruling("2024-04-12", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with storm won’t affect the copies.")
        ruling("2024-04-12", "Spells cast from zones other than a player’s hand and spells that were countered or otherwise failed to resolve are counted by the storm ability.")
    }
}
