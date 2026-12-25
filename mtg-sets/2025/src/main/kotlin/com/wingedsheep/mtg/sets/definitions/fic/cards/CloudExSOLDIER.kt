package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CloudExSOLDIER = card("Cloud, Ex-SOLDIER") {
    manaCost = "{2}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Human Soldier Mercenary"
    power = 4
    toughness = 4
    oracleText = "Haste\n" +
        "When Cloud enters, attach up to one target Equipment you control to it.\n" +
        "Whenever Cloud attacks, draw a card for each equipped attacking creature you control. Then if " +
        "Cloud has power 7 or greater, create two Treasure tokens."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Artifact.youControl().withSubtype("Equipment")), optional = true)
        effect = Effects.AttachTargetEquipmentToCreature(t, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.equipped().attacking()).count()) then
            Effects.If(Conditions.SourceMatches(GameObjectFilter.Creature.powerAtLeast(7)), Effects.CreateTreasure(2))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07b4e4f8-6a31-4533-be51-668ce3ddc84f.jpg?1783906375"
        ruling("2025-06-06", "You can't use Cloud's second ability to try to attach an Equipment to Cloud if that Equipment can't legally be attached to Cloud.")
    }
}
