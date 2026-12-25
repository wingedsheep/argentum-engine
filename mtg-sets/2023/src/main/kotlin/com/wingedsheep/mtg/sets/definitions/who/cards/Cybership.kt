package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val Cybership = card("Cybership") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 8
    toughness = 8
    oracleText = "Flying\n" +
        "Whenever this Vehicle deals combat damage to a player, put the top two cards of that player's " +
        "library onto the battlefield face down under your control. They're 2/2 Cyberman artifact creatures.\n" +
        "Crew 4"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(2, player = Player.TriggeringPlayer))
            move(
                cards, CardDestination.ToZone(Zone.BATTLEFIELD),
                faceDown = FaceDownMode.MORPH,
                entersWith = EntersWithCharacteristics(
                    faceDownCardTypes = setOf(CardType.ARTIFACT, CardType.CREATURE),
                    addedSubtypes = setOf(Subtype("Cyberman"))
                )
            )
        }
    }

    keywordAbility(KeywordAbility.crew(4))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "177"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0b9d006-7179-4d59-88ef-34b4d4b2e2fc.jpg?1783914616"
        ruling("2023-10-13", "If the face-down card has a morph ability, its controller may turn it face up by paying the associated morph cost.")
        ruling("2023-10-13", "The player who controls a face-down permanent may look at it at any time. Notably, if the cards were put on the battlefield face down from another player's library, the player that owns them does not get to look at those cards.")
        ruling("2023-10-13", "Double-faced permanents that are already on the battlefield can't be turned face down this way. However, a double-faced card can be put onto the battlefield face down from another zone this way.")
        ruling("2023-10-13", "Each creature turned face down this way or put onto the battlefield this way is a 2/2 Cyberman artifact creature with no name and no color.")
        ruling("2023-10-13", "If, for any reason, the face-down creature is turned face up, the effect making it a Cyberman ends. It will be whatever is printed on the card.")
    }
}
