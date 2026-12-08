package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cylian Sunsinger — Conflux #80 (canonical printing)
 * {1}{G} · Creature — Elf Shaman 2/2
 *
 * {R}{G}{W}: This creature and each other creature with the same name as it get +3/+3 until end of turn.
 *
 * The group is walked once at resolution ([Effects.ForEachInGroup]) over every creature — any
 * controller — sharing the source's name (`SharesNameWith(Self)`, which matches the source itself).
 * The name is read from projected state, so a renamed source pumps creatures with its *current*
 * name; if the source has left the battlefield before resolution, the card it became still
 * carries the name, so the creatures sharing it are pumped anyway (second ruling).
 */
val CylianSunsinger = card("Cylian Sunsinger") {
    manaCost = "{1}{G}"
    colorIdentity = "RGW"
    typeLine = "Creature — Elf Shaman"
    power = 2
    toughness = 2
    oracleText = "{R}{G}{W}: This creature and each other creature with the same name as it get +3/+3 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{R}{G}{W}")
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.sharingNameWith(EffectTarget.Self)),
            Effects.ModifyStats(3, 3, EffectTarget.IterationEntity),
        )
        description = "{R}{G}{W}: This creature and each other creature with the same name as it get +3/+3 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Jesper Ejsing"
        flavorText = "\"The sun shines bright upon the strong.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90665426-118e-4f0b-8222-1b516678a2f5.jpg?1783942475"
        ruling(
            "2009-02-01",
            "When the ability resolves, it gives the +3/+3 bonus to the source of the ability and each other " +
                "creature that shares a name with that source, even if that source isn't actually named Cylian " +
                "Sunsinger. This could happen if Skill Borrower gains this ability, or if Cylian Sunsinger's name " +
                "is changed (due to Mirrorweave, perhaps) before the ability resolves."
        )
        ruling(
            "2009-02-01",
            "If Cylian Sunsinger has left the battlefield by the time its ability resolves, its ability will " +
                "affect each creature whose name is the same as the name Cylian Sunsinger had as it last existed " +
                "on the battlefield."
        )
    }
}
