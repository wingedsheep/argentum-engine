package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GiantInheritance = card("Giant Inheritance") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +5/+5 and has \"Whenever this creature attacks, create a Monster Role " +
        "token attached to up to one target attacking creature.\" (Enchanted creature gets +1/+1 and has " +
        "trample.)\n" +
        "When this Aura is put into a graveyard from the battlefield, return it to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(5, 5, Filters.EnchantedCreature)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.attacks()
                val attacker = target(TargetFilter.AttackingCreature, optional = true)
                effect = Effects.CreateRoleToken("Monster Role", attacker)
            },
            filter = Filters.EnchantedCreature
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e8d46e1-7aad-4e2b-82a5-af81cd6c8ae5.jpg?1783914986"
        ruling("2023-09-01", "If you don't choose a target attacking creature with the ability granted by Giant Inheritance, the Monster Role token won't be created.")
        ruling("2023-09-01", "A permanent can have multiple Roles attached to it if each one is controlled by a different player.")
        ruling("2023-09-01", "If two or more Roles controlled by the same player become attached to a permanent at the same time (perhaps due to an effect such as that of Doubling Season), that player chooses which one to keep and which are put into their owners' graveyards.")
        ruling("2023-09-01", "Roles are colorless enchantment tokens. Each one has the Aura and Role subtypes and the enchant creature ability.")
        ruling("2023-09-01", "Some spells and abilities that create Role tokens require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. The Role token won't be created.")
        ruling("2023-09-01", "In rare cases, a spell or ability might attempt to create a Role token enchanting a permanent that it can't legally enchant (because of an ability like protection from enchantments). In such cases, the Role token isn't created.")
        ruling("2023-09-01", "If a permanent has more than one Role attached to it controlled by the same player, each of those Roles except the one with the most recent timestamp is put into its owner's graveyard. This is a state-based action.")
        ruling("2023-09-01", "If the creature Giant Inheritance would enchant is an illegal target by the time the Aura spell resolves, the entire spell doesn't resolve. It's put into the graveyard from the stack, not the battlefield, so its last ability won't trigger.")
        ruling("2023-09-01", "Giant Inheritance will return to its owner's hand from the graveyard only if it's still in the graveyard when its ability resolves. If it leaves the graveyard before that point, it will stay in whatever zone it's in, even if it's returned to the graveyard before the ability resolves.")
        ruling("2023-09-01", "Hexproof and shroud won't prevent a Role from becoming attached to a permanent if the ability creating that Role attached to that permanent doesn't target it.")
        ruling("2023-09-01", "Cards in the Wilds of Eldraine main set create six different Role tokens: Cursed, Monster, Royal, Sorcerer, Wicked, and Young Hero. A seventh Role token, Virtuous, is created by Ellivere of the Wild Court, the commander of the \"Virtue and Valor\" Commander Deck.")
    }
}
