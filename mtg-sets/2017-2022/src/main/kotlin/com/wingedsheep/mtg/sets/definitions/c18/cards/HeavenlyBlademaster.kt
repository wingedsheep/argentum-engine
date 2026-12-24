package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeavenlyBlademaster = card("Heavenly Blademaster") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 3
    toughness = 6
    oracleText = "Flying, double strike\n" +
        "When this creature enters, you may attach any number of Auras and Equipment you control to it.\n" +
        "Other creatures you control get +1/+1 for each Aura and Equipment attached to this creature."

    keywords(Keyword.FLYING, Keyword.DOUBLE_STRIKE)

    val attachments = GameObjectFilter.Permanent.withAnySubtype("Aura", "Equipment")

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val options = gather(attachments.youControl().notAttachedToSource().couldAttachTo(EffectTarget.Self))
            val chosen = chooseAnyNumber(
                options, useTargetingUI = true,
                prompt = "Choose any number of Auras and Equipment to attach to Heavenly Blademaster",
            )
            run(Effects.ForEachInCollection(
                chosen,
                Effects.AttachTargetEquipmentToCreature(
                    equipmentTarget = EffectTarget.IterationEntity,
                    creatureTarget = EffectTarget.Self,
                ),
            ))
        }
    }

    staticAbility {
        val count = DynamicAmounts.battlefield(Player.Each, attachments.attachedToSource()).count()
        ability = GrantDynamicStats(GroupFilter.OtherCreaturesYouControl, count, count)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Zack Stella"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88549b0e-063a-4faf-984e-efff33522f14.jpg?1783934345"
        ruling("2018-07-13", "Because damage remains marked on a creature until it’s removed as the turn ends, nonlethal damage dealt to a creature you control may become lethal if Heavenly Blademaster leaves the battlefield during that turn or if an Aura or Equipment is removed from it.")
        ruling("2018-07-13", "You don’t move any Auras or Equipment until Heavenly Blademaster’s triggered ability is resolving. If Heavenly Blademaster is no longer on the battlefield, the Auras and Equipment you intended to attach to it remain as they were.")
        ruling("2018-07-13", "You can’t try to attach an Aura or Equipment to Heavenly Blademaster if that Aura or Equipment can’t legally be attached to it.")
    }
}
