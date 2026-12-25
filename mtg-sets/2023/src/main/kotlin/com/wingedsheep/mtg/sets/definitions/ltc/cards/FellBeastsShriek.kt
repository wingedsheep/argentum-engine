package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FellBeastsShriek = card("Fell Beast's Shriek") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Sorcery"
    oracleText = "Each opponent chooses a creature they control. Tap and goad the chosen creatures. (Until your " +
        "next turn, those creatures attack each combat if able and attack a player other than you if able.)\n" +
        "Splice onto instant or sorcery {2}{U}{R} (As you cast an instant or sorcery spell, you may reveal " +
        "this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    keywordAbility(KeywordAbility.Splice(ManaCost.parse("{2}{U}{R}"), onto = null))

    spell {
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachOpponent) {
                val creatures = gather(GameObjectFilter.Creature.youControl())
                chooseExactly(1, from = creatures, prompt = "Choose a creature to tap and goad", useTargetingUI = true)
            }
            run(Effects.TapCollection(chosen))
            run(Effects.ForEachInCollection(chosen, Effects.Goad(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "508"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50970601-519b-485a-81ba-280458f27d6a.jpg?1783914195"
        ruling("2023-11-03", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2023-11-03", "Any cards you splice onto a spell remain in your hand, regardless of what happens to the spell after you cast it.")
        ruling("2023-11-03", "The abilities spliced onto the spell happen last, after all of that spell's other effects.")
        ruling("2023-11-03", "If a spell is copied, choices made while casting it are copied, so the copy will have the same abilities spliced onto it as the original.")
        ruling("2023-11-03", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2023-11-03", "If all of the spell's targets are illegal when the spell tries to resolve, it won't resolve and none of its effects will happen, including those from cards spliced onto it.")
        ruling("2023-11-03", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2023-11-03", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2023-11-03", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any spell, although multiple cards with the same name may be spliced onto one spell.")
        ruling("2023-11-03", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent protects, or a player who goaded it.")
    }
}
