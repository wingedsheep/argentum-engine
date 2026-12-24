package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BansheeOfTheDreadChoir = card("Banshee of the Dread Choir") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "Myriad (Whenever this creature attacks, for each opponent other than defending player, you may " +
        "create a token copy that's tapped and attacking that player or a planeswalker they control. Exile " +
        "the tokens at end of combat.)\n" +
        "Whenever this creature deals combat damage to a player, that player discards a card."

    keywords(Keyword.MYRIAD)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Anthony Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09b7880c-ddd8-481a-9cf5-e39d0b9a48c9.jpg?1783938114"
        ruling("2015-11-04", "The token creatures all enter the battlefield at the same time.")
        ruling("2015-11-04", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities of the copied creature will also work.")
        ruling("2015-11-04", "The term “defending player” in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking at the time it became an attacking creature this combat, or the controller of the planeswalker the creature was attacking at the time it became an attacking creature this combat.")
        ruling("2015-11-04", "You choose whether each token is attacking the player or a planeswalker they control as the token is created.")
        ruling("2015-11-04", "If myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it’s attacking the player or a planeswalker they control.")
        ruling("2015-11-04", "Each token copies exactly what was printed on the original creature and nothing else. It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2015-11-04", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won’t trigger, including the myriad ability of the tokens. If there any costs to have a creature attack, those costs won’t apply to the tokens.")
        ruling("2015-11-04", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
    }
}
