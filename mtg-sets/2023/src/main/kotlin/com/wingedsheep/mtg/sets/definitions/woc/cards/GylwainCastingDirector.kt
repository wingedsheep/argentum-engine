package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GylwainCastingDirector = card("Gylwain, Casting Director") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Bard"
    power = 2
    toughness = 3
    oracleText = "Whenever Gylwain or another nontoken creature you control enters, choose one —\n" +
        "• Create a Royal Role token attached to that creature.\n" +
        "• Create a Sorcerer Role token attached to that creature.\n" +
        "• Create a Monster Role token attached to that creature."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another(GameObjectFilter.Creature.youControl().nontoken()).enters())
        effect = ModalEffect.chooseOne(
            mode("Create a Royal Role token attached to that creature.") {
                effect = Effects.CreateRoleToken("Royal Role", EffectTarget.TriggeringEntity)
            },
            mode("Create a Sorcerer Role token attached to that creature.") {
                effect = Effects.CreateRoleToken("Sorcerer Role", EffectTarget.TriggeringEntity)
            },
            mode("Create a Monster Role token attached to that creature.") {
                effect = Effects.CreateRoleToken("Monster Role", EffectTarget.TriggeringEntity)
            }
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Aurore Folny"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79e4242c-a53a-4287-976b-8e545888a1fa.jpg?1783914989"
        ruling("2023-09-01", "A permanent can have multiple Roles attached to it if each one is controlled by a different player.")
        ruling("2023-09-01", "If two or more Roles controlled by the same player become attached to a permanent at the same time (perhaps due to an effect such as that of Doubling Season), that player chooses which one to keep and which are put into their owners' graveyards.")
        ruling("2023-09-01", "Some spells and abilities that create Role tokens require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. The Role token won't be created.")
        ruling("2023-09-01", "Hexproof and shroud won't prevent a Role from becoming attached to a permanent if the ability creating that Role attached to that permanent doesn't target it.")
        ruling("2023-09-01", "Roles are colorless enchantment tokens. Each one has the Aura and Role subtypes and the enchant creature ability.")
        ruling("2023-09-01", "In rare cases, a spell or ability might attempt to create a Role token enchanting a permanent that it can't legally enchant (because of an ability like protection from enchantments). In such cases, the Role token isn't created.")
        ruling("2023-09-01", "Cards in the Wilds of Eldraine main set create six different Role tokens: Cursed, Monster, Royal, Sorcerer, Wicked, and Young Hero. A seventh Role token, Virtuous, is created by Ellivere of the Wild Court, the commander of the \"Virtue and Valor\" Commander Deck.")
        ruling("2023-09-01", "If a permanent has more than one Role attached to it controlled by the same player, each of those Roles except the one with the most recent timestamp is put into its owner's graveyard. This is a state-based action.")
    }
}
