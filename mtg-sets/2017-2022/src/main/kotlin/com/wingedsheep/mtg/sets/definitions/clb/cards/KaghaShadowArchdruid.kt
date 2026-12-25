package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KaghaShadowArchdruid = card("Kagha, Shadow Archdruid") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Elf Druid"
    power = 1
    toughness = 4
    oracleText = "Whenever Kagha attacks, it gains deathtouch until end of turn. Mill two cards. (Put the top two " +
        "cards of your library into your graveyard.)\n" +
        "Once during each of your turns, you may play a land or cast a permanent spell from among cards in " +
        "your graveyard that were put there from your library this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.Self) then Patterns.Library.mill(2)
    }

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Permanent.withStatePredicate(StatePredicate.PutIntoGraveyardFromLibraryThisTurn),
            duringYourTurnOnly = true, oncePerTurn = true, playsLands = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "279"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/6351adc8-2e44-4e5c-ae58-975b7332155e.jpg?1783922692"
        ruling("2022-06-10", "You must pay all costs when casting a spell this way.")
        ruling("2022-06-10", "If you play a land or cast a permanent spell from your graveyard using another permission, it won't count as the \"once during each of your turns\" for Kagha's effect.")
        ruling("2022-06-10", "You must follow the normal timing rules of the card you play from your graveyard.")
        ruling("2022-06-10", "Once you begin to cast the spell, losing control of Kagha won't affect it. You can finish casting it as normal.")
        ruling("2022-06-10", "If you play a land or cast a permanent spell from your graveyard via Kagha, and then have a new Kagha come under your control in the same turn, you may do so again that turn.")
    }
}
