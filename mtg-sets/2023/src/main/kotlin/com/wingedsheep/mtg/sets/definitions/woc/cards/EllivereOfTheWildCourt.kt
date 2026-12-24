package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EllivereOfTheWildCourt = card("Ellivere of the Wild Court") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Knight"
    power = 4
    toughness = 4
    oracleText = "Whenever Ellivere enters or attacks, create a Virtuous Role token attached to another target " +
        "creature you control. (If you control another Role on it, put that one into the graveyard. " +
        "Enchanted creature gets +1/+1 for each enchantment you control.)\n" +
        "Whenever an enchanted creature you control deals combat damage to a player, draw a card."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.CreateRoleToken("Virtuous Role", t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().enchanted()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Dmitry Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45851394-b8f3-4713-8239-afcb387d47c5.jpg?1783914992"
        ruling("2023-09-01", "Some spells and abilities that create Role tokens require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. The Role token won't be created.")
        ruling("2023-09-01", "Cards in the Wilds of Eldraine main set create six different Role tokens: Cursed, Monster, Royal, Sorcerer, Wicked, and Young Hero. A seventh Role token, Virtuous, is created by Ellivere of the Wild Court, the commander of the \"Virtue and Valor\" Commander Deck.")
        ruling("2023-09-01", "If two or more Roles controlled by the same player become attached to a permanent at the same time (perhaps due to an effect such as that of Doubling Season), that player chooses which one to keep and which are put into their owners' graveyards.")
        ruling("2023-09-01", "If a permanent has more than one Role attached to it controlled by the same player, each of those Roles except the one with the most recent timestamp is put into its owner's graveyard. This is a state-based action.")
        ruling("2023-09-01", "A permanent can have multiple Roles attached to it if each one is controlled by a different player.")
        ruling("2023-09-01", "Roles are colorless enchantment tokens. Each one has the Aura and Role subtypes and the enchant creature ability.")
        ruling("2023-09-01", "Hexproof and shroud won't prevent a Role from becoming attached to a permanent if the ability creating that Role attached to that permanent doesn't target it.")
        ruling("2023-09-01", "In rare cases, a spell or ability might attempt to create a Role token enchanting a permanent that it can't legally enchant (because of an ability like protection from enchantments). In such cases, the Role token isn't created.")
    }
}
