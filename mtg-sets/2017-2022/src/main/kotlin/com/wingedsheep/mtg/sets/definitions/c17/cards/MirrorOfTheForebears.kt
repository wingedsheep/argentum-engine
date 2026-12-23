package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MirrorOfTheForebears = card("Mirror of the Forebears") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a creature type.\n" +
        "{1}: Until end of turn, this artifact becomes a copy of target creature you control of the chosen " +
        "type, except it's an artifact in addition to its other types."

    replacementEffect(EntersWithChoice(choiceType = ChoiceType.CREATURE_TYPE))

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter(GameObjectFilter.Creature.youControl().withChosenSubtype()))
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = t,
            affected = EffectTarget.Self,
            duration = Duration.EndOfTurn,
            exceptions = CopyExceptions(addedCardTypes = setOf(CardType.ARTIFACT)),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82e96f29-ce98-4e2d-8035-da3994ab66db.jpg?1783935931"
        ruling("2017-08-25", "If you somehow control a Mirror of the Forebears with no chosen creature type, its activated ability can’t be activated.")
        ruling("2017-08-25", "If an effect begins to apply to Mirror of the Forebears before it becomes a copy of another permanent, that effect will continue to apply. For example, if Mirror of the Forebears is activated twice in response to itself targeting first Spirit of the Hearth then Temur Sabertooth, the ability it has while it’s a copy of Temur Sabertooth can be activated and its effect will continue to apply while Mirror of the Forebears is a copy of Spirit of the Hearth.")
        ruling("2017-08-25", "If Mirror of the Forebears becomes a copy of a legendary creature you control, you’ll put one of them into your graveyard.")
        ruling("2017-08-25", "If Mirror of the Forebears copies a creature that’s copying something else, it will become whatever the target is copying.")
        ruling("2017-08-25", "Once the second ability of Mirror of the Forebears resolves, it no longer has that ability.")
        ruling("2017-08-25", "You must choose an existing creature type, such as Vampire or Cat. Card types such as “artifact” can’t be chosen.")
        ruling("2017-08-25", "If you activate the second ability of Mirror of the Forebears multiple times in a turn in response to itself, then each time one of those abilities resolves, it will overwrite whatever Mirror of the Forebears is copying. Mirror of the Forebears will wind up as a copy of the permanent targeted by the last ability to resolve. When the turn ends, all instances of the ability will wear off at the same time.")
        ruling("2017-08-25", "You can’t choose multiple creature types, such as “Cat Warrior.” A Cat Warrior is both a Cat and a Warrior. It’s affected by anything that affects either type and unaffected by things that affect non-Cat or non-Warrior creatures.")
        ruling("2017-08-25", "Mirror of the Forebears copies the printed values of the target creature, plus any copy effects that have been applied to it. It won’t copy counters on that creature or effects that have changed its power, toughness, types, color, or so on. Notably, it won’t copy effects that made the target creature become a creature.")
        ruling("2017-08-25", "Mirror of the Forebears becomes an artifact in addition to its other types. This is a copiable value that other effects may copy.")
        ruling("2017-08-25", "If Mirror of the Forebears becomes a copy of a creature that itself has an ability that asks you to choose a creature type as it enters the battlefield and another ability that references “the chosen creature type,” that ability won’t have a choice made for it. You won’t use the type chosen for Mirror of the Forebears.")
        ruling("2017-08-25", "If Mirror of the Forebears becomes a creature the same turn it enters the battlefield, you can’t attack with it or use any of its {T} abilities (if it gains any) unless it has haste.")
    }
}
