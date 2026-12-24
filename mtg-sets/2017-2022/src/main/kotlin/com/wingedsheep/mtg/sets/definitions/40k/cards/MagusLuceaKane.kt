package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagusLuceaKane = card("Magus Lucea Kane") {
    manaCost = "{1}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Human Tyranid Wizard"
    power = 1
    toughness = 1
    oracleText = "Spiritual Leader — At the beginning of combat on your turn, put a +1/+1 counter on target creature.\n" +
        "Psychic Stimulus — {T}: Add {C}{C}. When you next cast a spell with {X} in its mana cost or " +
        "activate an ability with {X} in its activation cost this turn, copy that spell or ability. You " +
        "may choose new targets for the copy. (A copy of a permanent spell becomes a token.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(2) then Effects.CreateDelayedTrigger(
            trigger = Triggers.or(
                Triggers.you.casts(requires = setOf(SpellCastPredicate.HasXInCost)),
                Triggers.you.activatesAbility(requireXInCost = true, includeManaAbilities = true)
            ),
            fireOnce = true,
            effect = Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity)
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Bartek Fedyczak"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f86e7cc-2b6e-49d0-964e-bba0c51cc11d.jpg?1783920949"
        ruling("2022-10-07", "The copy is created on the stack, so it's not \"cast\" or \"activated.\" Creating the copy won't cause abilities that trigger when a player casts a spell or activates an ability to trigger.")
        ruling("2022-10-07", "Any choices made when the spell or ability resolves won't have been made yet when it's copied. Any such choices will be made separately when the copy resolves.")
        ruling("2022-10-07", "If the spell or ability has damage divided as it was put onto the stack, the division can't be changed, although the targets receiving that damage still can. The same is true of spells and abilities that distribute counters.")
        ruling("2022-10-07", "The {C}{C} created by the mana ability doesn't need to be spent on the next spell or ability with {X} in its cost in order to copy it. That spell or ability will be copied even if that mana is spent on something else or not spent on anything at all.")
        ruling("2022-10-07", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities are activated abilities and will have a colon in their reminder text. Triggered abilities (starting with \"when,\" \"whenever,\" or \"at\") that ask a player to pay {X} aren't copied.")
        ruling("2022-10-07", "A spell or ability with a cost that includes X, but not the mana symbol {X}, won't be copied.")
        ruling("2022-10-07", "Spells with additional costs that include {X} won't be affected by Magus Lucea Kane. {X} must be in the spell's mana cost.")
        ruling("2022-10-07", "If the spell or ability that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2022-10-07", "You can't choose to pay any additional costs for a copied spell. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2022-10-07", "If a permanent spell is copied, it's put onto the battlefield as a token as the spell resolves rather than putting the copy of the spell onto the battlefield. The rules that apply to a permanent spell becoming a permanent apply to a copy of a spell becoming a token.")
        ruling("2022-10-07", "The copy will resolve before the original spell or ability does.")
        ruling("2022-10-07", "Magus Lucea Kane's ability will copy any spell or activated ability whose mana cost or activation cost contains {X}, not just one with targets.")
        ruling("2022-10-07", "The copy has the same value of X.")
        ruling("2022-10-07", "A copy is created even if the spell or ability that caused the delayed triggered ability to trigger has been countered by the time that delayed triggered ability resolves. The copy resolves before the original spell.")
        ruling("2022-10-07", "The token that a resolving copy of a spell becomes isn't said to have been \"created.\"")
        ruling("2022-10-07", "The copy will have the same targets as the spell or ability it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If the spell is a permanent spell with targets, such as an Aura, you may also choose a new target for that spell. The new targets must be legal. If, for any target, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
    }
}
