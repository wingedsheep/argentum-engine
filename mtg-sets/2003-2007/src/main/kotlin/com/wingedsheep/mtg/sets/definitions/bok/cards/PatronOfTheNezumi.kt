package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PatronOfTheNezumi = card("Patron of the Nezumi") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Spirit"
    power = 6
    toughness = 6
    oracleText = "Rat offering (You may cast this spell any time you could cast an instant by sacrificing a Rat and " +
        "paying the difference in mana costs between this and the sacrificed Rat. Mana cost includes color.)\n" +
        "Whenever a permanent is put into an opponent's graveyard, that player loses 1 life."

    keywordAbility(KeywordAbility.offering("Rat", "{5}{B}{B}"))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.ownedByOpponent()).dies()
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.OwnerOfTriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/622e5d64-11ec-4eb5-8160-b2fb8a333812.jpg?1783944198"
        ruling("2005-02-01", "Patron of the Nezumi’s ability triggers even if an event puts this and multiple other permanents into the graveyard at the same time (Wrath of God, gang blocks, etc.)")
    }
}
