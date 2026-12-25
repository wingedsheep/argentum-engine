package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RosnakhtHeirOfRohgahh = card("Rosnakht, Heir of Rohgahh") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Kobold Warrior"
    power = 0
    toughness = 1
    oracleText = "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end of " +
        "turn.)\n" +
        "Heroic — Whenever you cast a spell that targets Rosnakht, create a 0/1 red Kobold creature token " +
        "named Kobolds of Kher Keep."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true), Effects.ModifyStats(1, 0, EffectTarget.IterationEntity))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.TargetsSource))
        effect = Effects.CreateToken(
            power = 0, toughness = 1, count = 1,
            creatureTypes = setOf("Kobold"),
            colors = setOf(Color.RED),
            name = "Kobolds of Kher Keep",
            imageUri = "https://cards.scryfall.io/normal/front/7/4/74f7dd3d-dbb9-4cbd-8d06-381cb6a0de33.jpg?1783921127"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Chris Seaman"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/013e33d4-7d08-4773-a570-469ae3cf92f2.jpg?1783921468"
        ruling("2022-09-09", "Rosnakht, Heir of Rohgahh's last ability goes on the stack above the spell that caused it to trigger and resolves first. It resolves even if that spell is countered or otherwise left the stack.")
    }
}
