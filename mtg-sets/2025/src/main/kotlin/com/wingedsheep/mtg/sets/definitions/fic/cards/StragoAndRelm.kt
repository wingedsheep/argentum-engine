package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StragoAndRelm = card("Strago and Relm") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Wizard"
    power = 1
    toughness = 3
    oracleText = "Sketch and Lore — {2}{R}, {T}: Target opponent exiles cards from the top of their library until " +
        "they exile an instant, sorcery, or creature card. You may cast that card without paying its mana " +
        "cost. If you cast a creature spell this way, it gains haste and \"At the beginning of the end " +
        "step, sacrifice this creature.\" Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap)
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val (hit, seen) = gatherUntilMatch(GameObjectFilter.InstantOrSorcery or GameObjectFilter.Creature, player = t.asPlayer)
            exile(seen)
            val chosen = chooseSpell(hit, prompt = "Cast that card without paying its mana cost")
            val cast = runStoringCollection { Effects.CastFromCollectionWithoutPayingCost(chosen, storeCastTo = it) }
            ifNotEmpty(cast, GameObjectFilter.Creature) {
                run(Effects.GrantKeywordToSpell(Keyword.HASTE, cast.asTarget))
                run(Effects.GrantTriggeredAbility(
                    grantedTriggeredAbility {
                        trigger = Triggers.anyPlayer.beginningOf(Step.END)
                        effect = Effects.SacrificeTarget(EffectTarget.Self)
                    }, cast.asTarget, Duration.Permanent
                ))
            }
        }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Darius Zablockis"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8c971d0-9ac4-4b34-ae19-1152c1c9dac1.jpg?1783906354"
        ruling("2025-06-06", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2025-06-06", "You cast the card while Strago and Relm's ability is resolving and still on the stack. You can't wait to play it later in the turn. Timing restrictions based on its types are ignored.")
        ruling("2025-06-06", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when playing it without paying its mana cost.")
    }
}
