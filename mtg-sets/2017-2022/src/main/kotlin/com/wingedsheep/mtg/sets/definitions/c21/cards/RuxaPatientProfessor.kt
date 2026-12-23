package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RuxaPatientProfessor = card("Ruxa, Patient Professor") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Bear Druid"
    power = 4
    toughness = 4
    oracleText = "Whenever Ruxa enters or attacks, return target creature card with no abilities from your " +
        "graveyard to your hand.\n" +
        "Creatures you control with no abilities get +1/+1.\n" +
        "For each creature you control with no abilities, you may have that creature assign its combat " +
        "damage as though it weren't blocked."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter(Filters.CreatureWithNoAbilities.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHand(t)
    }

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(Filters.CreatureWithNoAbilities.youControl()))
    }

    staticAbility {
        ability = AssignCombatDamageAsUnblocked(GroupFilter(Filters.CreatureWithNoAbilities.youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Ilse Gort"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e07b8142-6a49-46e7-b862-41f89a59b894.jpg?1783927589"
        ruling("2021-04-16", "Auras and Equipment that grant abilities will use the words \"gains\" or \"has,\" and they'll list a keyword ability or an ability in quotation marks. A creature with no abilities affected by such an Aura or Equipment would no longer get the +1/+1 bonus or be able to assign combat damage as though it weren't blocked. If the Aura or Equipment does not give the creature any abilities, the creature will continue to benefit from Ruxa's last two abilities.")
        ruling("2021-04-16", "Notably, neither of Ruxa's last two abilities give any creatures an ability.")
        ruling("2021-04-16", "For each attacking creature you control with no abilities, you decide whether it will assign combat damage to the blocking creatures or if it will assign combat damage to the player or planeswalker it's attacking. You can't split damage assignment between them. You make this decision individually for each qualifying creature just before it deals combat damage.")
        ruling("2021-04-16", "A creature or creature card with no abilities is one with no rules text at all. This includes true vanilla creatures (including Grizzly Bears, Runeclaw Bear, Bear Cub, and other adorable bear students), face-down creatures, many tokens, and creatures that have lost their abilities. Abilities that function only in zones other than the battlefield count. For example, a creature with cycling {2} is not a creature with no abilities.")
    }
}
