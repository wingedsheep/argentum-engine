package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Snake Umbra
 * {2}{G}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +1/+1 and has "Whenever this creature deals damage to an opponent, you
 * may draw a card."
 * Umbra armor
 *
 * The damage trigger is granted to the enchanted creature (as Helm of the Ghastlord grants its
 * draw), so it is controlled by the creature's controller: "you" draws and "an opponent" is
 * measured from that player, even when the Aura's controller is someone else.
 */
val SnakeUmbra = card("Snake Umbra") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nEnchanted creature gets +1/+1 and has \"Whenever this creature deals " +
        "damage to an opponent, you may draw a card.\"\n" +
        "Umbra armor (If enchanted creature would be destroyed, instead remove all damage from it " +
        "and destroy this Aura.)"

    keywords(Keyword.UMBRA_ARMOR)
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            grantedTriggeredAbility {
                trigger = Triggers.self.dealsDamage(Recipient.Opponent)
                effect = Effects.May(Effects.DrawCards(1))
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "207"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a011820-80c6-484f-84be-f07f0e45f1a8.jpg"
    }
}
