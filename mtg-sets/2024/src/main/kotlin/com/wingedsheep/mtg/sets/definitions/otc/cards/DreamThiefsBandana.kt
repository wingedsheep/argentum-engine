package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val DreamThiefsBandana = card("Dream-Thief's Bandana") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature deals combat damage to a player, look at the top card of their " +
        "library, then exile it face down. For as long as it remains exiled, you may play it, and mana of " +
        "any type can be spent to cast that spell.\n" +
        "Equip {1}"

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, player = Player.TriggeringPlayer))
            exile(top, Player.TriggeringPlayer, faceDown = FaceDownMode.HIDDEN)
            run(Effects.GrantMayPlayFromExile(top, MayPlayExpiry.Permanent, withAnyManaType = true))
        }
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Danny Schwartz"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dccdb6cc-dfad-4c7e-9550-3dd12f3e9c79.jpg?1783911961"
        ruling("2024-04-12", "You may look at and play cards exiled face down with Dream-Thief's Bandana's first ability (and spend mana of any type to do so) even if Dream-Thief's Bandana and/or the equipped creature leaves the battlefield. If another player gains control of Dream-Thief's Bandana and/or the equipped creature, that player can't look at or play cards already exiled with Dream-Thief's Bandana, and you still can.")
        ruling("2024-04-12", "Playing an exiled card causes it to leave exile. You can't play it multiple times.")
        ruling("2024-04-12", "You pay all costs and follow all normal timing rules for cards played from exile with Dream-Thief's Bandana's first ability. For example, if the exiled card is a land card, you may play it only during your main phase while the stack is empty.")
        ruling("2024-04-12", "If you leave the game, any remaining face-down exiled cards remain exiled face down indefinitely. No player may look at them.")
    }
}
