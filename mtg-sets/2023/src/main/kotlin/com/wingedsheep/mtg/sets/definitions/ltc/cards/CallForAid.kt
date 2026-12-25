package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CallForAid = card("Call for Aid") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Gain control of all creatures target opponent controls until end of turn. Untap those creatures. " +
        "They gain haste until end of turn. You can't attack that player this turn. You can't sacrifice " +
        "those creatures this turn."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val you = storePlayer()
            val creatures = gather(GameObjectFilter.Creature.targetPlayerControls(t))
            run(Effects.ForEachInCollection(creatures,
                Effects.GainControl(EffectTarget.IterationEntity, Duration.EndOfTurn) then
                    Effects.Untap(EffectTarget.IterationEntity) then
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity) then
                    Effects.GrantStaticAbility(
                        CantBeSacrificed(GroupFilter.source()), EffectTarget.IterationEntity, gainsAbility = false
                    )
            ))
            forEachPlayer(t.asPlayer) {
                run(Effects.GrantStaticAbility(
                    CantAttackYou(GroupFilter(GameObjectFilter.Creature.targetPlayerControls(you.asTarget))),
                    EffectTarget.Controller
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Nino Is"
        flavorText = "\"We must hasten. The beacons of Gondor are alight. War is kindled.\"\n—Gandalf"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/7072b75a-64ab-4894-943e-fc0b779ca60e.jpg?1783916029"
        ruling("2023-06-16", "If an effect instructs you to sacrifice a creature, and you control any creatures other than the ones you gained control of with Call for Aid this turn, you must sacrifice one of them. You can't try to sacrifice one of the creatures you gained control of, fail, and therefore ignore the effect.")
        ruling("2023-06-16", "You can't sacrifice the creatures you gained control of with Call for Aid this turn for any reason. If an effect instructs you to sacrifice one of them, you can't and it remains on the battlefield. You also can't sacrifice any of them to pay a cost that requires you to sacrifice a creature.")
    }
}
