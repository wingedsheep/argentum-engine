package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.dsl.livingWeapon
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KaldraCompleat = card("Kaldra Compleat") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Living weapon\n" +
        "Indestructible\n" +
        "Equipped creature gets +5/+5 and has first strike, trample, indestructible, haste, and \"Whenever " +
        "this creature deals combat damage to a creature, exile that creature.\"\n" +
        "Equip {7}"

    livingWeapon()

    keywords(Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = ModifyStats(5, 5, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
                effect = Effects.Exile(EffectTarget.DamageRecipient)
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    equipAbility("{7}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "227"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87cc2855-6b14-44dd-a398-7dc2bbae081f.jpg?1783926807"
    }
}
