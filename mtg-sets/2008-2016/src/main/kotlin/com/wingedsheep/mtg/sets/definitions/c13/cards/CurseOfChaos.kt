package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val CurseOfChaos = card("Curse of Chaos") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever a player attacks enchanted player with one or more creatures, that attacking player may " +
        "discard a card. If the player does, they draw a card."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).isAttacked()
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.May(
                Effects.IfYouDo(
                    action = Effects.Discard(1),
                    then = Effects.DrawCards(1),
                ),
                prompt = "Discard a card to draw a card?",
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Jason A. Engle"
        flavorText = "\"Let them cry for mercy. The only one who can hear them is me.\"\n—Siglind the Conqueror"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd95b9aa-1abb-4a10-a622-51a2bb578d17.jpg?1783939670"
        ruling("2013-10-17", "The Curse subtype has no inherent rules meaning, but two cards in the Innistrad set (Bitterheart Witch and Witchbane Orb) refer to Curses.")
        ruling("2013-10-17", "Curse of Chaos’s ability will trigger only once per attacking player per combat phase, no matter how many creatures that player attacks with.")
        ruling("2013-10-17", "A Curse spell targets the player it will enchant like any other Aura spell, and a Curse stays on the battlefield like any other Aura. If the enchanted player gains protection from the Curse’s color (or any other characteristic the Curse has), the Curse will be put into its owner’s graveyard.")
        ruling("2013-10-17", "Curse is an enchantment type, not a creature type (or any other kind of subtype).")
        ruling("2013-10-17", "Each of the Curses can be attached to any player, including the player who cast the Curse.")
        ruling("2013-10-17", "The ability won’t trigger when a creature attacks a planeswalker controlled by the enchanted player.")
    }
}
