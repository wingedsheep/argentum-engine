package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyForOtherPossibleTargetsEffect
import com.wingedsheep.sdk.scripting.effects.PossibleTargetCopies
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZevlorElturelExile = card("Zevlor, Elturel Exile") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Tiefling Warrior"
    power = 4
    toughness = 2
    oracleText = "Haste\n" +
        "{2}, {T}: When you next cast an instant or sorcery spell that targets only a single opponent or a " +
        "single permanent an opponent controls this turn, for each other opponent, choose that player or a " +
        "permanent they control, copy that spell, and the copy targets the chosen player or permanent."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.CreateDelayedTrigger(
            effect = Effects.Pipeline {
            val opponents = collectFrom(Player.EachOpponent) { storePlayer() }
            run(Effects.ForEachInCollection(opponents, CopyForOtherPossibleTargetsEffect(
                        candidates = GameObjectFilter.Permanent, includePlayers = true,
                        selection = PossibleTargetCopies.ONE_CHOSEN, otherDefender = EffectTarget.IterationEntity
                    )))
        }, trigger = Triggers.you.casts(((GameObjectFilter.Instant or GameObjectFilter.Sorcery).targetsMatching(GameObjectFilter.Permanent.opponentControls()) or (GameObjectFilter.Instant or GameObjectFilter.Sorcery).targetsPlayer(Player.EachOpponent)).withSingleTarget()), fireOnce = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "296"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1e51138-9745-465d-84dd-27605f8a2264.jpg?1783922683"
        ruling("2022-06-10", "The delayed triggered ability can copy the spell that caused it to trigger even if that spell has been countered by the time that ability resolves.")
        ruling("2022-06-10", "If instant or sorcery spell could have multiple targets but only one target is chosen as it is cast, that spell will cause Zevlor's delayed triggered ability to trigger. The copies will similarly have only one target. For example, if you cast Explosive Entry (“Destroy up to one target artifact. Put a +1/+1 counter on up to one target creature”) targeting only a creature, the copies can each legally target a single creature.")
        ruling("2022-06-10", "You can't choose to pay any additional costs for the copies. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copies too. For example, if you sacrifice a 3/3 creature to cast Fling and then copy it, each copy of Fling will also deal 3 damage to its target.")
        ruling("2022-06-10", "Like any spell, each copy will check to see if its target is still legal as it tries to resolve.")
        ruling("2022-06-10", "If the spell has an X whose value was determined as it was cast (like Fireball does), the copy has the same value of X.")
        ruling("2022-06-10", "Zevlor, Elturel Exile has received an update to its Oracle text. The word “only” was inadvertently left off the printed card. The updated text is included above. Notably, an instant or sorcery spell with multiple targets will not cause the delayed triggered ability to trigger, even if only one of those targets is an opponent or an permanent an opponent controls.")
        ruling("2022-06-10", "If the spell is modal (that is, it has a bulleted list of choices), the copies will have the same mode(s). You can't choose different ones.")
        ruling("2022-06-10", "When the delayed triggered ability of Zevlor, Elturel Exile resolves, it may create one or more copies of a spell. You control each of the copies. Those copies are created on the stack, so they're not “cast.” Abilities that trigger when a player casts a spell won't trigger. The copies will then resolve like normal spells, after players get a chance to cast spells and activate abilities.")
        ruling("2022-06-10", "As you make your choices for each other opponent, you can choose that opponent or any permanent they control, but if the chosen player or permanent isn't a legal target for the spell, the copy won't be created.")
    }
}
