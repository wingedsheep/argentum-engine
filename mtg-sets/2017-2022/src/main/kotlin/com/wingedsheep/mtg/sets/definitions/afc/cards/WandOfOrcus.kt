package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WandOfOrcus = card("Wand of Orcus") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Whenever equipped creature attacks or blocks, it and Zombies you control gain deathtouch until " +
        "end of turn.\n" +
        "Whenever equipped creature deals combat damage to a player, create that many 2/2 black Zombie " +
        "creature tokens.\n" +
        "Equip {3}"

    triggeredAbility {
        trigger = Triggers.or(Triggers.attached.attacks(), Triggers.attached.blocks())
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.TriggeringEntity) then
            Patterns.Group.grantKeywordToAll(
                Keyword.DEATHTOUCH, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Zombie"))
            )
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(power = 2, toughness = 2, colors = setOf(Color.BLACK), creatureTypes = setOf("Zombie"), count = DynamicAmounts.triggerDamageAmount(), imageUri = "https://cards.scryfall.io/normal/front/3/d/3d13fb9e-6906-47d3-b22d-c8817b2403b3.jpg?1783925228")
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/510af4b7-289a-4de7-9a22-00fe1e8aaabf.jpg?1783926249"
    }
}
