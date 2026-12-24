package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val KheruMindEater = card("Kheru Mind-Eater") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 1
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever this creature deals combat damage to a player, that player exiles a card from their hand " +
        "face down.\n" +
        "You may look at cards exiled with this creature, and you may play lands and cast spells from " +
        "among those cards."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.TriggeringPlayer))
            val card = chooseExactly(1, hand, chooser = Chooser.TriggeringPlayer)
            move(
                card, CardDestination.ToZone(Zone.EXILE, Player.TriggeringPlayer),
                faceDown = FaceDownMode.HIDDEN, linkToSource = true, lookableInExile = true,
            )
        }
    }

    staticAbility {
        ability = GrantMayCastFromLinkedExile(filter = GameObjectFilter.Any)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6246cf3-76bd-476b-9cd9-789b6ad48887.jpg?1783935948"
        ruling("2017-08-25", "Once you begin to cast an exiled card, losing control of Kheru Mind-Eater won’t affect the spell.")
        ruling("2017-08-25", "The last ability of Kheru Mind-Eater only lets you cast cards exiled by that card. If Kheru Mind-Eater leaves the battlefield, the exiled cards are lost forever.")
        ruling("2017-08-25", "If another player gains control of Kheru Mind-Eater, that player can see all of the exiled cards and may play them. Once a player looks at a face-down exiled card, that player may look at that card any time later in the game.")
        ruling("2017-08-25", "You must pay the costs to cast the exiled cards. If one has an alternative cost, you may cast it for that cost instead.")
        ruling("2017-08-25", "You may play land cards exiled with Kheru Mind-Eater only if you have an available land play this turn.")
    }
}
