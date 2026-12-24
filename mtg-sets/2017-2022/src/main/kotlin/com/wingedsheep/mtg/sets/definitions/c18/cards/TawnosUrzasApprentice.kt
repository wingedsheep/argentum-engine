package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TawnosUrzasApprentice = card("Tawnos, Urza's Apprentice") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Artificer"
    power = 1
    toughness = 3
    oracleText = "Haste\n" +
        "{U}{R}, {T}: Copy target activated or triggered ability you control from an artifact source. You " +
        "may choose new targets for the copy. (Mana abilities can't be targeted.)"

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}{R}"), Costs.Tap)
        val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack.youControl().abilitySourceMatches(GameObjectFilter.Artifact))
        effect = Effects.CopyTargetSpellOrAbility(t)
        holdPriority = true
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "45"
        artist = "Matt Stewart"
        flavorText = "\"My master believes anything is achievable.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a031a6c1-d7d1-4980-ac8e-30440ff4408f.jpg?1783934328"
        ruling("2018-07-13", "Tawnos's ability targets an ability that is on the stack and creates another instance of that ability on the stack. It doesn't cause any object to gain an ability.")
        ruling("2018-07-13", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities (such as equip) are activated abilities and will have colons in their reminder text. An activated mana ability is one that produces mana as it resolves, not one that costs mana to activate.")
        ruling("2018-07-13", "If the ability is modal (that is, if it says, \"Choose one —\" or similar), the mode is copied and can't be changed.")
        ruling("2018-07-13", "If an ability is linked to a second ability, copies of that ability are also linked to that second ability. If the second ability refers to \"the exiled card,\" it refers to all cards exiled by the ability and the copy. For example, if Tidehollow Sculler's enters-the-battlefield ability is copied and two cards are exiled, they both return when Tidehollow Sculler leaves the battlefield.")
        ruling("2018-07-13", "If the ability divides damage or distributes counters among a number of targets (for example, the ability of Verdurous Gearhulk), the division and number of targets can't be changed. If you choose new targets, you must choose the same number of targets.")
        ruling("2018-07-13", "Any choices made when the ability resolves won't have been made yet when it's copied. Any such choices will be made separately when the copy resolves. If a triggered ability asks you to pay a cost (such as that of Mirrorworks), you pay that cost for the copy separately.")
        ruling("2018-07-13", "Triggered abilities use the word \"when,\" \"whenever,\" or \"at.\" They're often written as \"[Trigger condition], [effect].\" Some keyword abilities are triggered abilities and will have \"when,\" \"whenever,\" or \"at the beginning of\" in their reminder text.")
        ruling("2018-07-13", "The source of the copy is the same as the source of the original ability.")
        ruling("2018-07-13", "In some cases involving linked abilities, an ability requires information about \"the exiled card.\" When this happens, the ability gets multiple answers. If these answers are being used to determine the value of a variable, the sum is used. For example, if Soul Foundry's enters-the-battlefield ability is copied, two cards are exiled. The value of X in the activation cost of Soul Foundry's other ability is the sum of the two cards' mana values. As the ability resolves, you create a token copy of each card.")
        ruling("2018-07-13", "If the activated ability's cost contains a choice, such as a creature to sacrifice or a number of counters to remove, the copy uses that same information. You can't pay the cost again, even if you want to.")
        ruling("2018-07-13", "An \"artifact source\" is a permanent, spell, or card in any zone with the card type \"artifact.\" For example, Tawnos's ability can target a cycling ability you've activated if the discarded card is an artifact card.")
    }
}
