package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val JasmineBorealOfTheSeven = card("Jasmine Boreal of the Seven") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Druid"
    power = 2
    toughness = 4
    oracleText = "{T}: Add {G}{W}. Spend this mana only to cast creature spells with no abilities.\n" +
        "Creatures you control with no abilities can't be blocked by creatures with abilities."

    activatedAbility {
        cost = Costs.Tap
        val restriction = ManaRestriction.AllOf(
            listOf(ManaRestriction.CreatureSpellsOnly, ManaRestriction.SpellsWithoutAbilitiesOnly)
        )
        effect = Effects.AddMana(Color.GREEN, restriction = restriction) then
            Effects.AddMana(Color.WHITE, restriction = restriction)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    staticAbility {
        ability = CantBeBlockedBy(
            blockerFilter = GameObjectFilter.Creature.withCardPredicate(CardPredicate.Not(CardPredicate.HasNoAbilities)),
            filter = GroupFilter(Filters.CreatureWithNoAbilities.youControl())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Bastien L. Deharme"
        flavorText = "\"I've had my adventures. All I wish now is to sit in peace and speak with the pines.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1f5bcc4-3ec7-42ae-8e4b-80a9b9135ff0.jpg?1791785416"
        ruling("2022-09-09", "Checking whether a creature has abilities for Jasmine Boreal of the Seven’s last ability happens only once each combat, as blockers are declared. This means that, once a creature you control with no abilities has been blocked, giving an ability to a creature blocking it won’t cause the creature you control to become unblocked.")
        ruling("2022-09-09", "Some effects give spells a player controls an ability. In that case, mana from Jasmine Boreal of the Seven’s mana ability can’t be spent to cast that spell, even if it is a creature spell that normally has no abilities.")
    }
}
