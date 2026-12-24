package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.livingWeapon
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Scytheclaw = card("Scytheclaw") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Living weapon (When this Equipment enters, create a 0/0 black Phyrexian Germ creature token, then " +
        "attach this to it.)\n" +
        "Equipped creature gets +1/+1.\n" +
        "Whenever equipped creature deals combat damage to a player, that player loses half their life, " +
        "rounded up.\n" +
        "Equip {3}"

    livingWeapon(imageUri = "https://cards.scryfall.io/normal/front/d/5/d573bb59-5167-4578-8674-355f38d0b7be.jpg?1783938021")

    staticAbility {
        ability = ModifyStats(1, 1, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.LoseHalfLife(
            roundUp = true,
            target = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            lifePlayer = Player.TriggeringPlayer,
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a6e8004-7644-4694-8719-f9a36f9804f0.jpg?1783938105"
        ruling("2015-11-04", "Scytheclaw's triggered ability triggers and resolves after combat damage is dealt. For example, if the Germ token deals 1 combat damage to a player with 10 life, combat damage will reduce that player's life total to 9. Then Scytheclaw's ability will cause the player to lose 5 life, leaving the player at 4.")
        ruling("2020-08-07", "If the Germ token is destroyed, the Equipment remains on the battlefield as with any other Equipment.")
        ruling("2020-08-07", "Like other Equipment, each Equipment with living weapon has an equip cost. You can pay this cost to attach an Equipment to another creature you control. Once the Germ token is no longer equipped, it will be put into your graveyard and subsequently cease to exist, unless another effect raises its toughness above 0.")
        ruling("2020-08-07", "If the living weapon trigger causes two Germs to be created (due to an effect such as that of Doubling Season), the Equipment becomes attached to one of them. The other will be put into your graveyard and subsequently cease to exist, unless another effect raises its toughness above 0.")
        ruling("2020-08-07", "The Germ token enters the battlefield as a 0/0 creature and the Equipment becomes attached to it before state-based actions would cause the token to die. Abilities that trigger as the token enters the battlefield see that a 0/0 creature entered the battlefield.")
    }
}
