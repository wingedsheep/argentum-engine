package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

val DeathInHeaven = card("Death in Heaven") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I, II — Target player mills two cards, then exiles their graveyard.\n" +
        "III — Put all creature cards exiled with this enchantment onto the battlefield face down under " +
        "your control. They're 2/2 Cyberman artifact creatures."

    sagaChapter(1) {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            mill(2, Player.TargetPlayer)
            val graveyard = gather(Zone.GRAVEYARD, Player.TargetPlayer)
            exile(graveyard, linkToSource = true)
        }
    }

    sagaChapter(2) {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            mill(2, Player.TargetPlayer)
            val graveyard = gather(Zone.GRAVEYARD, Player.TargetPlayer)
            exile(graveyard, linkToSource = true)
        }
    }

    sagaChapter(3) {
        effect = Effects.Pipeline {
            val cards = filter(gather(CardSource.FromLinkedExile()), GameObjectFilter.Creature)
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

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96c55c73-eed0-433c-b1a4-c2edae06a77f.jpg?1783914658"
        ruling("2023-10-13", "Double-faced permanents that are already on the battlefield can't be turned face down this way. However, a double-faced card can be put onto the battlefield face down from another zone this way.")
        ruling("2023-10-13", "The player who controls a face-down permanent may look at it at any time. Notably, if the cards were put on the battlefield face down from another player's library, the player that owns them does not get to look at those cards.")
        ruling("2023-10-13", "If the face-down card has a morph ability, its controller may turn it face up by paying the associated morph cost.")
        ruling("2023-10-13", "Each creature turned face down this way or put onto the battlefield this way is a 2/2 Cyberman artifact creature with no name and no color.")
        ruling("2023-10-13", "If, for any reason, the face-down creature is turned face up, the effect making it a Cyberman ends. It will be whatever is printed on the card.")
    }
}
