package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stigma Lasher
 * {R}{R}
 * Creature — Elemental Shaman
 * 2/2
 *
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * Whenever this creature deals damage to a player, that player can't gain life for the rest of the game.
 *
 * Any damage, not only combat damage (Marsh Viper's `dealsDamage(Recipient.AnyPlayer)`). The lock is
 * Screaming Nemesis's `LockLifeGain` with its default `Duration.Permanent`, so it outlives the Lasher.
 */
val StigmaLasher = card("Stigma Lasher") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Shaman"
    power = 2
    toughness = 2
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "Whenever this creature deals damage to a player, that player can't gain life for the rest of the game."

    keywords(Keyword.WITHER)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        effect = Effects.LockLifeGain(target = EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Aleksi Briclot"
        flavorText = "The Extinguisher's curse lasted long after her departure."
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce5d1fd4-0543-46ce-bcea-1695fc04e85b.jpg?1783942681"
        ruling("2008-08-01", "Once the last ability resolves, it will be in effect for the rest of the game. It doesn't matter if Stigma Lasher remains on the battlefield or not.")
        ruling("2008-08-01", "If a player has been dealt damage by Stigma Lasher, the following things are true: — Spells and abilities that would normally cause that player to gain life still resolve, but the life-gain part simply has no effect. — If a cost includes having that player gain life (like Invigorate's alternative cost does), that cost can't be paid. — Effects that would replace having that player gain life with some other effect won't be able to do anything because it's impossible for that player to gain life. — Effects that replace an event with having that player gain life (like Words of Worship's effect does) will end up replacing the event with nothing. — If an effect says to set that player's life total to a certain number, and that number is higher than the player's current life total, that part of the effect won't do anything. (If the number is lower than that player's current life total, the effect will work as normal.)")
    }
}
