package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.RemoveKeywordStatic
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Magebane Armor
 * {3}
 * Artifact — Equipment
 *
 * Equipped creature gets +2/+4 and loses flying.
 * Prevent all noncombat damage that would be dealt to equipped creature.
 * Equip {2}
 *
 * The prevention is a continuous [PreventDamage] replacement keyed to [Recipient.EquippedCreature]
 * and scoped to noncombat damage (General's Kabuto's shape with the damage type flipped); combat
 * damage still gets through.
 */
val MagebaneArmor = card("Magebane Armor") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+4 and loses flying.\n" +
        "Prevent all noncombat damage that would be dealt to equipped creature.\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(2, 4, Filters.EquippedCreature)
    }

    staticAbility {
        ability = RemoveKeywordStatic(Keyword.FLYING, Filters.EquippedCreature)
    }

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.EquippedCreature,
                damageType = DamageType.NonCombat
            )
        )
    )

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "214"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95b0f586-a100-4817-93f8-1ee2df39ce03.jpg?1783942356"
        ruling(
            "2009-10-01",
            "Magebane Armor causes the equipped creature to lose flying at the time it became equipped. " +
                "Any ability that grants that creature flying that starts to work later (such as a Jump that " +
                "resolves later, or a Levitation that comes under your control later) will work normally.",
        )
    }
}
