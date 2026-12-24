package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val PrimordialMist = card("Primordial Mist") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, you may manifest the top card of your library. (Put it onto " +
        "the battlefield face down as a 2/2 creature. Turn it face up any time for its mana cost if it's a " +
        "creature card.)\n" +
        "Exile a face-down permanent you control face up: You may play that card this turn. (You still pay " +
        "its costs. Timing rules still apply.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.May(Patterns.Library.manifest())
    }

    activatedAbility {
        cost = Costs.ExilePermanentsFixed(filter = GameObjectFilter.Permanent.faceDown())
        effect = Effects.Pipeline {
            run(Effects.GrantMayPlayFromExile(gather(CardSource.ExiledAsCost)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Titus Lunter"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6e8229f-a47e-4492-8f4b-10de141eb821.jpg?1783934341"
        ruling("2018-07-13", "Activating Primordial Mist's last ability doesn't trigger abilities that trigger \"when [something] is turned face up.\"")
        ruling("2018-07-13", "There are no cards in this set that would turn a face-down instant or sorcery card on the battlefield face up, but some older cards can try to do this. If something tries to turn a face-down instant or sorcery card on the battlefield face up, reveal that card to show all players it's an instant or sorcery card. The permanent remains on the battlefield face down. Abilities that trigger when a permanent turns face up won't trigger, because even though you revealed the card, it never turned face up.")
        ruling("2018-07-13", "Turning a permanent face up or face down doesn't change whether that permanent is tapped or untapped.")
        ruling("2018-07-13", "If a face-down permanent you control leaves the battlefield, you must reveal it. You must also reveal all face-down spells and permanents you control if you leave the game or if the game ends.")
        ruling("2018-07-13", "At any time, you can look at a face-down permanent you control. You can't look at face-down permanents you don't control unless an effect instructs you to do so.")
        ruling("2018-07-13", "Because the permanent is on the battlefield both before and after it's turned face up, turning a permanent face up doesn't cause any enters-the-battlefield abilities to trigger.")
        ruling("2018-07-13", "Because face-down creatures don't have a name, they can't have the same name as any other creature or share any creature types with any other creature, even another face-down creature.")
        ruling("2018-07-13", "You must ensure that your face-down spells and permanents can easily be differentiated from each other. You're not allowed to mix up the cards that represent them on the battlefield to confuse other players. The order they entered the battlefield should remain clear. Common methods for indicating this include using markers or dice, or simply placing them in order on the battlefield. You must also track how each became face down (manifested, cast face down using a morph ability, and so on).")
        ruling("2018-07-13", "A permanent that turns face up or face down changes characteristics but is otherwise the same permanent. Spells and abilities that were targeting that permanent, as well as Auras and Equipment that were attached to the permanent, aren't affected.")
        ruling("2018-07-13", "Casting an exiled card causes it to leave exile. You can't cast it multiple times.")
        ruling("2018-07-13", "Any time you have priority, you may turn a manifested creature face up by revealing that it's a creature card (ignoring any type-changing effects that might be applying to it) and paying its mana cost. This is a special action. It doesn't use the stack and can't be responded to.")
        ruling("2018-07-13", "Some previous Magic sets feature double-faced cards, which have a Magic card face on each side rather than a Magic card face on one side and a Magic card back on the other. If a double-faced card is manifested, it will be put onto the battlefield face down. While face down, it can't transform. If the front face of the card is a creature card, you can turn it face up by paying its mana cost. If you do, its front face will be up. Although a double-faced card can enter the battlefield face down, one already on the battlefield can't be turned face down.")
        ruling("2018-07-13", "If an effect tries to return a face-down creature to the battlefield after it leaves (such as Aminatou's second ability or Adarkar Valkyrie's delayed triggered ability), that effect returns the card face up. If it tries to put an instant or sorcery card onto the battlefield this way, that card remains in its current zone instead.")
        ruling("2018-07-13", "If you somehow control a face-down token, you may exile it to activate Primordial Mist's last ability, but you won't be able to cast that token.")
        ruling("2018-07-13", "The face-down permanent is a 2/2 creature with no name, mana cost, creature types, or abilities. It's colorless and has a mana value of 0. Other effects that apply to the permanent can still grant or change any of these characteristics.")
        ruling("2018-07-13", "If you activate Primordial Mist's last ability but don't play the exiled card this turn, it remains exiled.")
        ruling("2018-07-13", "The face-down characteristics of a permanent are copiable values. If another object becomes a copy of a face-down creature or if a token is created that's a copy of a face-down creature, that new object is a 2/2 colorless face-up creature with no abilities.")
        ruling("2018-07-13", "You may play a land exiled this way only if you have an available land play this turn.")
        ruling("2018-07-13", "You'll still pay all costs for a spell cast this way, including additional costs. You may also pay alternative costs such as evoke costs.")
        ruling("2018-07-13", "You must follow the normal timing permissions and restrictions of each card you play.")
    }
}
