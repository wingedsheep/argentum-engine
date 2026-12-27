package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VirtusTheVeiled = card("Virtus the Veiled") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Azra Assassin"
    power = 1
    toughness = 1
    oracleText = "Partner with Gorm the Great (When this creature enters, target player may put Gorm into their hand from their library, then shuffle.)\n" +
        "Deathtouch\n" +
        "Whenever Virtus deals combat damage to a player, that player loses half their life, rounded up."

    partnerWith("Gorm the Great")

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.LoseHalfLife(roundUp = true, target = EffectTarget.PlayerRef(Player.TriggeringPlayer), lifePlayer = Player.TriggeringPlayer)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a45a631-f899-4414-8e0a-64d987e9ba8b.jpg?1783934879"
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2018-06-08", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2018-06-08", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2018-06-08", "Both commanders start in the command zone, and the remaining 98 cards of your deck are shuffled to become your library.")
        ruling("2018-06-08", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Khorvath and Sylvia are your commanders, your deck may contain cards with red and/or white in their color identity, but not blue, black, or green.")
        ruling("2018-06-08", "In a Two-Headed Giant game, a player's life total is the same as their team's life total.")
        ruling("2018-06-08", "Virtus's last ability triggers and resolves after combat damage is dealt. For example, if Virtus deals 1 combat damage to a player with 10 life, combat damage will reduce that player's life total to 9. Then its ability will cause the player to lose 5 life, leaving the player at 4.")
        ruling("2018-06-08", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from one of them, not from both of them combined. Command Beacon's effect puts one into your hand from the command zone, not both.")
        ruling("2018-06-08", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander. For more information on the Commander variant, please visit Wizards.com/Commander.")
        ruling("2018-06-08", "The triggered ability of the \"partner with\" keyword still triggers in a Commander game. If your other commander has somehow ended up in your library, you can find it. You can also target another player who might have that card in their library.")
        ruling("2018-06-08", "To have two commanders, both must have the partner ability (featured in the Magic: The Gathering—Commander™ (2016 Edition) set) or corresponding \"partner with\" abilities as the game begins. A creature with a \"partner with\" ability can't partner with any creature other than its designated partner. Losing a partner ability during the game doesn't cause either to cease to be your commander.")
    }
}
