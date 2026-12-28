package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val FightTheFight = card("Fight the _____ Fight") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "When this Aura enters, you may put a name sticker on it. When you do, enchanted creature fights up to one target creature you don't control.\n" +
        "Enchanted creature gets +0/+2 for each name sticker on this Aura with eight or more letters."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(
            StickerKind.NAME, recipient = EffectTarget.Self,
            whenPlaced = Effects.ReflexiveTrigger(Effects.Nothing, optional = false) {
                val enemy = target(TargetFilter.Creature.youDontControl(), optional = true)
                effect = Effects.Fight(EffectTarget.EnchantedCreature, enemy)
            }
        )
    }

    staticAbility {
        val count = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.NameStickers(minLetters = 8))
        ability = GrantDynamicStats(Filters.AttachedCreature, DynamicAmounts.fixed(0), count * 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5dcd89f-a626-4dcb-ae73-7b8605747099.jpg?1783920554"
        ruling("2022-10-07", "If you choose not to put a name sticker on this Aura as its enters-the-battlefield ability resolves, the reflexive trigger that causes the fight won’t trigger. Putting a name sticker on this Aura after that point won’t cause it to trigger.")
    }
}
