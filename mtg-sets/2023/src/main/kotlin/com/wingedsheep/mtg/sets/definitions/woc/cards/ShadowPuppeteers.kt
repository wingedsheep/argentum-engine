package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShadowPuppeteers = card("Shadow Puppeteers") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Wizard"
    power = 4
    toughness = 4
    oracleText = "Flying, ward {2}\n" +
        "When this creature enters, create two 1/1 black Faerie Rogue creature tokens with flying.\n" +
        "Whenever a creature you control with flying attacks, you may have it become a red Dragon with " +
        "base power and toughness 4/4 in addition to its other colors and types until end of turn."

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Faerie", "Rogue"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/d/6/d680c3f1-a3c0-4f38-8958-2402612c8dd1.jpg?1783914993"
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withKeyword(Keyword.FLYING)).attacks()
        effect = Effects.May(
            Effects.AddSubtype("Dragon", EffectTarget.TriggeringEntity) then
                Effects.AddColor(Color.RED, EffectTarget.TriggeringEntity, Duration.EndOfTurn) then
                Effects.SetBasePowerAndToughness(4, 4, EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Cristi Balanescu"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2ad71a49-8a93-462f-a2c3-9362b33481fa.jpg?1783914989"
        ruling("2023-09-01", "If the creature loses flying before Shadow Puppeteers's last ability resolves, the creature will still become a red Dragon with base power and toughness 4/4 in addition to its other colors and types until end of turn. It won't gain flying.")
        ruling("2023-09-01", "If the creature stops being a creature before Shadow Puppeteers's last ability resolves, it will become red until end of turn in addition to its other colors. Since it's not a creature, it won't gain the Dragon subtype, and it won't have base power and toughness 4/4.")
        ruling("2023-09-01", "Shadow Puppeteers's last ability overwrites any previous effects that set the creature's power and/or toughness to specific values. Any power- or toughness-setting effects that start to apply after Shadow Puppeteers's last ability resolves will overwrite this effect.")
        ruling("2023-09-01", "Shadow Puppeteers's last ability doesn't remove any abilities the creature has.")
        ruling("2023-09-01", "Effects that modify a creature's power and/or toughness, such as the one created by Squeak By or a +1/+1 counter, will apply to the creature no matter when they started to take effect.")
    }
}
