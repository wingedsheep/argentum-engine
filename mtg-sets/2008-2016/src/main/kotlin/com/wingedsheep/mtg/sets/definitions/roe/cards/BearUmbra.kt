package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Bear Umbra
 * {2}{G}{G}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +2/+2 and has "Whenever this creature attacks, untap all lands you control."
 * Umbra armor
 *
 * The attack trigger is granted to the enchanted creature the Invocation of Saint Traft way
 * ([GrantTriggeredAbility] over the default attached-creature filter). As a granted ability it is
 * controlled by the creature's controller, so "you" is that player even when the Aura's controller
 * is someone else.
 */
val BearUmbra = card("Bear Umbra") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nEnchanted creature gets +2/+2 and has \"Whenever this creature attacks, " +
        "untap all lands you control.\"\n" +
        "Umbra armor (If enchanted creature would be destroyed, instead remove all damage from it " +
        "and destroy this Aura.)"

    keywords(Keyword.UMBRA_ARMOR)
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            grantedTriggeredAbility {
                trigger = Triggers.self.attacks()
                effect = Patterns.Group.untapGroup(GroupFilter(GameObjectFilter.Land.youControl()))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "177"
        artist = "Howard Lyon"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/212a953b-3205-41bf-a5b2-5b852e889c5a.jpg"
    }
}
