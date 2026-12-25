package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.events.Recipient

val AvengingDruid = card("Avenging Druid") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 3
    oracleText = "Whenever this creature deals damage to an opponent, you may reveal cards from the top of your " +
        "library until you reveal a land card. If you do, put that card onto the battlefield and put all " +
        "other cards revealed this way into your graveyard."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        effect = Effects.May(Effects.Pipeline {
            val (land, cards) = gatherUntilMatch(GameObjectFilter.Land)
            reveal(cards)
            move(land, CardDestination.ToZone(Zone.BATTLEFIELD))
            toGraveyard(exclude(cards, land))
        })
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "105"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fca9fd31-639a-4fbc-84bd-c3078df29c0a.jpg?1783946506"
        ruling("2004-10-04", "The ability does not work if all damage is prevented.")
        ruling("2004-10-04", "Putting a land onto the battlefield does not count as playing a land.")
    }
}
