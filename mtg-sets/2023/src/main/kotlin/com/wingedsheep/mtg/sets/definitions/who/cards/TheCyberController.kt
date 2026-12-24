package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val TheCyberController = card("The Cyber-Controller") {
    manaCost = "{X}{U}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Artifact Creature — Cyberman"
    power = 3
    toughness = 3
    oracleText = "When The Cyber-Controller enters, each opponent mills X cards. Put all creature cards milled this " +
        "way onto the battlefield face down under your control. They're 2/2 Cyberman artifact creatures.\n" +
        "Other artifact creatures you control get +1/+1."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val milled = collectFrom(Player.EachOpponent) {
                val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.xValue()))
                move(cards, CardDestination.ToZone(Zone.GRAVEYARD))
                cards
            }
            val creatures = filter(milled, GameObjectFilter.Creature)
            move(
                creatures, CardDestination.ToZone(Zone.BATTLEFIELD),
                faceDown = FaceDownMode.MORPH,
                entersWith = EntersWithCharacteristics(
                    faceDownCardTypes = setOf(CardType.ARTIFACT, CardType.CREATURE),
                    addedSubtypes = setOf(Subtype("Cyberman"))
                )
            )
        }
    }

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.ArtifactCreature.youControl(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Pavel Kolomeyets"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cab0df1-d53f-4208-9ff9-d015aac20141.jpg?1783914639"
        ruling("2023-10-13", "Double-faced permanents that are already on the battlefield can't be turned face down this way. However, a double-faced card can be put onto the battlefield face down from another zone this way.")
        ruling("2023-10-13", "If, for any reason, the face-down creature is turned face up, the effect making it a Cyberman ends. It will be whatever is printed on the card.")
        ruling("2023-10-13", "The player who controls a face-down permanent may look at it at any time. Notably, if the cards were put on the battlefield face down from another player's library, the player that owns them does not get to look at those cards.")
        ruling("2023-10-13", "If the face-down card has a morph ability, its controller may turn it face up by paying the associated morph cost.")
        ruling("2023-10-13", "Each creature turned face down this way or put onto the battlefield this way is a 2/2 Cyberman artifact creature with no name and no color.")
    }
}
