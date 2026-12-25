package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val AbstruseArchaic = card("Abstruse Archaic") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Creature — Avatar"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "{1}, {T}: Copy target activated or triggered ability you control from a colorless source. You may " +
        "choose new targets for the copy. (Mana abilities can't be targeted.)"

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack.youControl().abilitySourceMatches(GameObjectFilter.Any.withCardPredicate(CardPredicate.IsColorless)))
        effect = Effects.CopyTargetSpellOrAbility(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "712"
        artist = "Hristo D. Chukov"
        flavorText = "Unburdened from mortality, archaics wander the Vastlands seeking knowledge only they can comprehend."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fc2871b-c685-4951-b8e2-7370b9668f7e.jpg?1783915488"
        ruling("2023-07-28", "In some cases involving linked abilities, an ability requires information about \"the exiled card.\" When this happens, the ability gets multiple answers. If these answers are being used to determine the value of a variable, the sum is used. If an ability attempts to create a token that is a copy of \"the exiled card,\" it creates a token for each card exiled this way that is a copy of that card.")
        ruling("2023-07-28", "Abstruse Archaic's ability can copy activated and triggered abilities of dungeons, emblems, planes, and phenomenons. It can't copy the Planechase-specific \"planeswalking ability\" or the triggered abilities associated with the monarch or initiative designations, as those abilities have no source.")
        ruling("2023-07-28", "If the activated ability's cost contains a choice, such as a creature to sacrifice or a number of counters to remove, the copy uses that same information. You can't pay the cost again, even if you want to.")
        ruling("2023-07-28", "The source of the copy is the same as the source of the original ability.")
        ruling("2023-07-28", "If the ability is modal (that is, if it says, \"Choose one —\" or similar), the mode is copied and can't be changed.")
        ruling("2023-07-28", "If the ability divides damage or distributes counters among a number of targets, the division and number of targets can't be changed. If you choose new targets, you must choose the same number of targets.")
        ruling("2023-07-28", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities (such as equip) are activated abilities and will have colons in their reminder text. An activated mana ability is one that produces mana as it resolves, not one that costs mana to activate.")
        ruling("2023-07-28", "If an ability is linked to a second ability, copies of that ability are also linked to that second ability. If the second ability refers to \"the exiled card,\" it refers to all cards exiled by the ability and the copy. For example, if Tidehollow Sculler's enters-the-battlefield ability is copied and two cards are exiled, they both return when Tidehollow Sculler leaves the battlefield.")
        ruling("2023-07-28", "Any choices made when the ability resolves won't have been made yet when it's copied. Any such choices will be made separately when the copy resolves. If a triggered ability asks you to pay a cost, you pay that cost for the copy separately.")
        ruling("2023-07-28", "Triggered abilities use the word \"when,\" \"whenever,\" or \"at.\" They're often written as \"[Trigger condition], [effect].\" Some keyword abilities are triggered abilities and will have \"when,\" \"whenever,\" or \"at the beginning of\" in their reminder text.")
        ruling("2023-07-28", "Abstruse Archaic's ability targets an ability that is on the stack and creates another instance of that ability on the stack. It doesn't cause any object to gain an ability.")
    }
}
