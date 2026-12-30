//region block: polyfills
(function () {
  if (typeof Math.imul === 'undefined') {
    Math.imul = function imul(a, b) {
      return (a & 4.29490176E9) * (b & 65535) + (a & 65535) * (b | 0) | 0;
    };
  }
}());
(function () {
  if (typeof ArrayBuffer.isView === 'undefined') {
    ArrayBuffer.isView = function (a) {
      return a != null && a.__proto__ != null && a.__proto__.__proto__ === Int8Array.prototype.__proto__;
    };
  }
}());
(function () {
  if (typeof Array.prototype.fill === 'undefined') {
    // Polyfill from https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Array/fill#Polyfill
    Object.defineProperty(Array.prototype, 'fill', {value: function (value) {
      // Steps 1-2.
      if (this == null) {
        throw new TypeError('this is null or not defined');
      }
      var O = Object(this); // Steps 3-5.
      var len = O.length >>> 0; // Steps 6-7.
      var start = arguments[1];
      var relativeStart = start >> 0; // Step 8.
      var k = relativeStart < 0 ? Math.max(len + relativeStart, 0) : Math.min(relativeStart, len); // Steps 9-10.
      var end = arguments[2];
      var relativeEnd = end === undefined ? len : end >> 0; // Step 11.
      var finalValue = relativeEnd < 0 ? Math.max(len + relativeEnd, 0) : Math.min(relativeEnd, len); // Step 12.
      while (k < finalValue) {
        O[k] = value;
        k++;
      }
      ; // Step 13.
      return O;
    }});
  }
  [Int8Array, Int16Array, Uint16Array, Int32Array, Float32Array, Float64Array].forEach(function (TypedArray) {
    if (typeof TypedArray.prototype.fill === 'undefined') {
      Object.defineProperty(TypedArray.prototype, 'fill', {value: Array.prototype.fill});
    }
  });
}());
(function () {
  if (typeof Math.clz32 === 'undefined') {
    Math.clz32 = function (log, LN2) {
      return function (x) {
        var asUint = x >>> 0;
        if (asUint === 0) {
          return 32;
        }
        return 31 - (log(asUint) / LN2 | 0) | 0; // the "| 0" acts like math.floor
      };
    }(Math.log, Math.LN2);
  }
}());
(function () {
  if (typeof String.prototype.startsWith === 'undefined') {
    Object.defineProperty(String.prototype, 'startsWith', {value: function (searchString, position) {
      position = position || 0;
      return this.lastIndexOf(searchString, position) === position;
    }});
  }
}());
//endregion
//region block: imports
var imul_0 = Math.imul;
var isView = ArrayBuffer.isView;
var clz32 = Math.clz32;
//endregion
//region block: pre-declaration
initMetadataForInterface(CharSequence, 'CharSequence');
initMetadataForInterface(Comparable, 'Comparable');
initMetadataForClass(Number_0, 'Number');
initMetadataForClass(Exception, 'Exception', Exception$Exception_init_$Create$, Error);
initMetadataForClass(RuntimeException, 'RuntimeException', RuntimeException$RuntimeException_init_$Create$, Exception);
initMetadataForClass(UnsupportedOperationException, 'UnsupportedOperationException', UnsupportedOperationException$UnsupportedOperationException_init_$Create$, RuntimeException);
initMetadataForClass(IllegalArgumentException, 'IllegalArgumentException', IllegalArgumentException$IllegalArgumentException_init_$Create$, RuntimeException);
initMetadataForClass(NoSuchElementException, 'NoSuchElementException', NoSuchElementException$NoSuchElementException_init_$Create$, RuntimeException);
initMetadataForClass(IndexOutOfBoundsException, 'IndexOutOfBoundsException', IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$, RuntimeException);
initMetadataForClass(IllegalStateException, 'IllegalStateException', IllegalStateException$IllegalStateException_init_$Create$, RuntimeException);
initMetadataForClass(ConcurrentModificationException, 'ConcurrentModificationException', ConcurrentModificationException$ConcurrentModificationException_init_$Create$, RuntimeException);
initMetadataForClass(ArithmeticException, 'ArithmeticException', ArithmeticException$ArithmeticException_init_$Create$, RuntimeException);
initMetadataForClass(NumberFormatException, 'NumberFormatException', NumberFormatException$NumberFormatException_init_$Create$, IllegalArgumentException);
initMetadataForClass(Error_0, 'Error', Error$Error_init_$Create$, Error);
initMetadataForClass(NoClassDefFoundError, 'NoClassDefFoundError', VOID, Error_0);
initMetadataForClass(ExceptionInInitializerError, 'ExceptionInInitializerError', VOID, Error_0);
initMetadataForClass(NullPointerException, 'NullPointerException', NullPointerException$NullPointerException_init_$Create$, RuntimeException);
initMetadataForClass(ClassCastException, 'ClassCastException', ClassCastException$ClassCastException_init_$Create$, RuntimeException);
initMetadataForClass(asSequence$$inlined$Sequence$1);
initMetadataForClass(asIterable$$inlined$Iterable$1);
initMetadataForCompanion(Char$Companion);
initMetadataForClass(Char, 'Char', VOID, VOID, [Comparable]);
initMetadataForInterface(Collection, 'Collection');
initMetadataForInterface(KtSet, 'Set', VOID, VOID, [Collection]);
initMetadataForInterface(KtList, 'List', VOID, VOID, [Collection]);
initMetadataForInterface(Map$Entry, 'Entry');
initMetadataForInterface(KtMap, 'Map');
initMetadataForCompanion(Enum$Companion);
initMetadataForClass(Enum, 'Enum', VOID, VOID, [Comparable]);
initMetadataForCompanion(Long$Companion);
initMetadataForClass(Long, 'Long', VOID, Number_0, [Comparable]);
initMetadataForInterface(FunctionAdapter, 'FunctionAdapter');
initMetadataForClass(ToStringTableEntry, 'ToStringTableEntry');
initMetadataForObject(Digit, 'Digit');
initMetadataForObject(Letter, 'Letter');
initMetadataForInterface(Comparator, 'Comparator');
initMetadataForObject(Unit, 'Unit');
initMetadataForClass(AbstractCollection, 'AbstractCollection', VOID, VOID, [Collection]);
initMetadataForClass(AbstractMutableCollection, 'AbstractMutableCollection', VOID, AbstractCollection, [Collection]);
initMetadataForClass(AbstractMutableList$IteratorImpl, 'IteratorImpl');
initMetadataForClass(AbstractMutableList, 'AbstractMutableList', VOID, AbstractMutableCollection, [KtList, Collection]);
initMetadataForClass(AbstractMap, 'AbstractMap', VOID, VOID, [KtMap]);
initMetadataForClass(AbstractMutableMap, 'AbstractMutableMap', VOID, AbstractMap, [KtMap]);
initMetadataForClass(AbstractMutableSet, 'AbstractMutableSet', VOID, AbstractMutableCollection, [KtSet, Collection]);
initMetadataForCompanion(ArrayList$Companion);
initMetadataForClass(ArrayList, 'ArrayList', ArrayList$ArrayList_init_$Create$, AbstractMutableList, [KtList, Collection]);
initMetadataForClass(HashMap, 'HashMap', HashMap$HashMap_init_$Create$, AbstractMutableMap, [KtMap]);
initMetadataForClass(HashMapValues, 'HashMapValues', VOID, AbstractMutableCollection, [Collection]);
initMetadataForClass(HashMapEntrySetBase, 'HashMapEntrySetBase', VOID, AbstractMutableSet, [KtSet, Collection]);
initMetadataForClass(HashMapEntrySet, 'HashMapEntrySet', VOID, HashMapEntrySetBase);
initMetadataForClass(HashMapValuesDefault$iterator$1);
initMetadataForClass(HashMapValuesDefault, 'HashMapValuesDefault', VOID, AbstractMutableCollection);
initMetadataForClass(HashSet, 'HashSet', HashSet$HashSet_init_$Create$, AbstractMutableSet, [KtSet, Collection]);
initMetadataForCompanion(InternalHashMap$Companion);
initMetadataForClass(InternalHashMap$Itr, 'Itr');
initMetadataForClass(InternalHashMap$KeysItr, 'KeysItr', VOID, InternalHashMap$Itr);
initMetadataForClass(InternalHashMap$ValuesItr, 'ValuesItr', VOID, InternalHashMap$Itr);
initMetadataForClass(InternalHashMap$EntriesItr, 'EntriesItr', VOID, InternalHashMap$Itr);
initMetadataForClass(InternalHashMap$EntryRef, 'EntryRef', VOID, VOID, [Map$Entry]);
function containsAllEntries(m) {
  var tmp$ret$0;
  $l$block_0: {
    // Inline function 'kotlin.collections.all' call
    var tmp;
    if (isInterface(m, Collection)) {
      tmp = m.n();
    } else {
      tmp = false;
    }
    if (tmp) {
      tmp$ret$0 = true;
      break $l$block_0;
    }
    var _iterator__ex2g4s = m.i();
    while (_iterator__ex2g4s.j()) {
      var element = _iterator__ex2g4s.k();
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      var entry = element;
      var tmp_0;
      if (!(entry == null) && isInterface(entry, Map$Entry)) {
        tmp_0 = this.b6(entry);
      } else {
        tmp_0 = false;
      }
      if (!tmp_0) {
        tmp$ret$0 = false;
        break $l$block_0;
      }
    }
    tmp$ret$0 = true;
  }
  return tmp$ret$0;
}
initMetadataForInterface(InternalMap, 'InternalMap');
initMetadataForClass(InternalHashMap, 'InternalHashMap', InternalHashMap$InternalHashMap_init_$Create$, VOID, [InternalMap]);
initMetadataForObject(LinkedHashMap$EmptyHolder, 'EmptyHolder');
initMetadataForClass(LinkedHashMap, 'LinkedHashMap', LinkedHashMap$LinkedHashMap_init_$Create$, HashMap, [KtMap]);
initMetadataForClass(LinkedHashSet, 'LinkedHashSet', LinkedHashSet$LinkedHashSet_init_$Create$, HashSet, [KtSet, Collection]);
initMetadataForClass(NoWhenBranchMatchedException, 'NoWhenBranchMatchedException', NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$, RuntimeException);
initMetadataForInterface(KClass, 'KClass');
initMetadataForClass(KClassImpl, 'KClassImpl', VOID, VOID, [KClass]);
initMetadataForObject(NothingKClassImpl, 'NothingKClassImpl', VOID, KClassImpl);
initMetadataForClass(PrimitiveKClassImpl, 'PrimitiveKClassImpl', VOID, KClassImpl);
initMetadataForClass(SimpleKClassImpl, 'SimpleKClassImpl', VOID, KClassImpl);
initMetadataForInterface(KProperty1, 'KProperty1');
initMetadataForObject(PrimitiveClasses, 'PrimitiveClasses');
initMetadataForClass(StringBuilder, 'StringBuilder', StringBuilder$StringBuilder_init_$Create$_0, VOID, [CharSequence]);
initMetadataForCompanion(Regex$Companion);
initMetadataForClass(Regex, 'Regex');
initMetadataForClass(MatchGroup, 'MatchGroup');
initMetadataForInterface(MatchNamedGroupCollection, 'MatchNamedGroupCollection', VOID, VOID, [Collection]);
initMetadataForClass(findNext$1$groups$1, VOID, VOID, AbstractCollection, [MatchNamedGroupCollection]);
initMetadataForClass(AbstractList, 'AbstractList', VOID, AbstractCollection, [KtList]);
initMetadataForClass(findNext$1$groupValues$1, VOID, VOID, AbstractList);
initMetadataForClass(findNext$1);
initMetadataForClass(sam$kotlin_Comparator$0, 'sam$kotlin_Comparator$0', VOID, VOID, [Comparator, FunctionAdapter]);
initMetadataForClass(AbstractList$IteratorImpl, 'IteratorImpl');
initMetadataForCompanion(AbstractList$Companion);
initMetadataForClass(AbstractMap$values$1$iterator$1);
initMetadataForCompanion(AbstractMap$Companion);
initMetadataForClass(AbstractMap$values$1, VOID, VOID, AbstractCollection);
initMetadataForCompanion(AbstractSet$Companion);
initMetadataForCompanion(ArrayDeque$Companion);
initMetadataForClass(ArrayDeque, 'ArrayDeque', ArrayDeque$ArrayDeque_init_$Create$, AbstractMutableList);
initMetadataForObject(EmptyList, 'EmptyList', VOID, VOID, [KtList]);
initMetadataForObject(EmptyIterator, 'EmptyIterator');
initMetadataForInterface(MapWithDefault, 'MapWithDefault', VOID, VOID, [KtMap]);
initMetadataForObject(EmptyMap, 'EmptyMap', VOID, VOID, [KtMap]);
initMetadataForClass(IntIterator, 'IntIterator');
initMetadataForInterface(DropTakeSequence, 'DropTakeSequence');
initMetadataForClass(TakeSequence$iterator$1);
initMetadataForClass(TakeSequence, 'TakeSequence', VOID, VOID, [DropTakeSequence]);
initMetadataForClass(TransformingSequence$iterator$1);
initMetadataForClass(TransformingSequence, 'TransformingSequence');
initMetadataForClass(GeneratorSequence$iterator$1);
initMetadataForClass(GeneratorSequence, 'GeneratorSequence');
initMetadataForObject(EmptySequence, 'EmptySequence', VOID, VOID, [DropTakeSequence]);
initMetadataForObject(EmptySet, 'EmptySet', VOID, VOID, [KtSet]);
initMetadataForObject(NaturalOrderComparator, 'NaturalOrderComparator', VOID, VOID, [Comparator]);
initMetadataForCompanion(IntRange$Companion);
initMetadataForClass(IntProgression, 'IntProgression');
initMetadataForClass(IntRange, 'IntRange', VOID, IntProgression);
initMetadataForClass(IntProgressionIterator, 'IntProgressionIterator', VOID, IntIterator);
initMetadataForCompanion(IntProgression$Companion);
initMetadataForClass(DelimitedRangesSequence$iterator$1);
initMetadataForClass(DelimitedRangesSequence, 'DelimitedRangesSequence');
initMetadataForClass(UnsafeLazyImpl, 'UnsafeLazyImpl');
initMetadataForObject(UNINITIALIZED_VALUE, 'UNINITIALIZED_VALUE');
initMetadataForClass(Pair, 'Pair');
initMetadataForClass(Span, 'Span');
initMetadataForCompanion(Op$Companion);
initMetadataForClass(Op, 'Op', VOID, Enum);
initMetadataForObject(TokenKind$LParen, 'LParen');
initMetadataForObject(TokenKind$RParen, 'RParen');
initMetadataForObject(TokenKind$Or, 'Or');
initMetadataForObject(TokenKind$And, 'And');
initMetadataForObject(TokenKind$Not, 'Not');
initMetadataForObject(TokenKind$Term, 'Term');
initMetadataForClass(Token, 'Token');
initMetadataForClass(AndNode, 'AndNode');
initMetadataForClass(OrNode, 'OrNode');
initMetadataForClass(NotNode, 'NotNode');
initMetadataForClass(AtomNode, 'AtomNode');
initMetadataForClass(ParseError, 'ParseError');
initMetadataForClass(Fix, 'Fix');
initMetadataForObject(ColorSugar$ColorParse$Colorless, 'Colorless');
initMetadataForObject(ColorSugar$ColorParse$Multi, 'Multi');
initMetadataForObject(ColorSugar$ColorParse$Mono, 'Mono');
initMetadataForClass(ColorSugar$ColorParse$Colors, 'Colors');
initMetadataForClass(ColorSugar$ColorParse$Count, 'Count');
initMetadataForClass(ColorSugar$ColorParse$Error, 'Error');
initMetadataForObject(ColorSugar, 'ColorSugar');
initMetadataForClass(Evaluator$CompileResult, 'CompileResult');
initMetadataForObject(Evaluator, 'Evaluator');
initMetadataForClass(Lexer$KeyOpMatch, 'KeyOpMatch');
initMetadataForClass(Lexer$ParsedValue, 'ParsedValue');
initMetadataForObject(Lexer, 'Lexer');
initMetadataForClass(ManaCostMatch$CostColors, 'CostColors');
initMetadataForObject(ManaCostMatch, 'ManaCostMatch');
initMetadataForClass(MatcherResult$Ok, 'Ok');
initMetadataForClass(MatcherResult$Err, 'Err');
initMetadataForClass(Matchers$NumericField, 'NumericField');
initMetadataForClass(Matchers$entry$1);
initMetadataForObject(Matchers, 'Matchers');
initMetadataForClass(Parser$ParseAst, 'ParseAst');
initMetadataForClass(Parser$State, 'State');
initMetadataForClass(Parser$NodeKind, 'NodeKind', VOID, Enum);
initMetadataForObject(Parser, 'Parser');
function get_backFaceName() {
  return null;
}
function get_printingSetCodes() {
  return emptyList();
}
function get_printedNames() {
  return emptyList();
}
function get_loyalty() {
  return null;
}
function get_view() {
  return new SearchView(this);
}
initMetadataForInterface(SearchCard, 'SearchCard');
initMetadataForClass(SearchView, 'SearchView');
initMetadataForCompanion(SearchQuery$Companion);
initMetadataForClass(SearchQuery, 'SearchQuery');
initMetadataForClass(SearchKey, 'SearchKey');
initMetadataForClass(CompiledQuery, 'CompiledQuery');
initMetadataForClass(QueryError, 'QueryError');
initMetadataForClass(QueryFix, 'QueryFix');
initMetadataForClass(JsSearchCard, 'JsSearchCard', VOID, VOID, [SearchCard]);
//endregion
function CharSequence() {
}
function Comparable() {
}
function Number_0() {
}
function UnsupportedOperationException$UnsupportedOperationException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  UnsupportedOperationException.call($this);
  return $this;
}
function UnsupportedOperationException$UnsupportedOperationException_init_$Create$() {
  var tmp = UnsupportedOperationException$UnsupportedOperationException_init_$Init$(objectCreate(protoOf(UnsupportedOperationException)));
  captureStack(tmp, UnsupportedOperationException$UnsupportedOperationException_init_$Create$);
  return tmp;
}
function UnsupportedOperationException$UnsupportedOperationException_init_$Init$_0(message, $this) {
  RuntimeException$RuntimeException_init_$Init$_0(message, $this);
  UnsupportedOperationException.call($this);
  return $this;
}
function UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0(message) {
  var tmp = UnsupportedOperationException$UnsupportedOperationException_init_$Init$_0(message, objectCreate(protoOf(UnsupportedOperationException)));
  captureStack(tmp, UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0);
  return tmp;
}
function UnsupportedOperationException() {
  captureStack(this, UnsupportedOperationException);
}
function IllegalArgumentException$IllegalArgumentException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  IllegalArgumentException.call($this);
  return $this;
}
function IllegalArgumentException$IllegalArgumentException_init_$Create$() {
  var tmp = IllegalArgumentException$IllegalArgumentException_init_$Init$(objectCreate(protoOf(IllegalArgumentException)));
  captureStack(tmp, IllegalArgumentException$IllegalArgumentException_init_$Create$);
  return tmp;
}
function IllegalArgumentException$IllegalArgumentException_init_$Init$_0(message, $this) {
  RuntimeException$RuntimeException_init_$Init$_0(message, $this);
  IllegalArgumentException.call($this);
  return $this;
}
function IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message) {
  var tmp = IllegalArgumentException$IllegalArgumentException_init_$Init$_0(message, objectCreate(protoOf(IllegalArgumentException)));
  captureStack(tmp, IllegalArgumentException$IllegalArgumentException_init_$Create$_0);
  return tmp;
}
function IllegalArgumentException$IllegalArgumentException_init_$Init$_1(message, cause, $this) {
  RuntimeException$RuntimeException_init_$Init$_1(message, cause, $this);
  IllegalArgumentException.call($this);
  return $this;
}
function IllegalArgumentException$IllegalArgumentException_init_$Create$_1(message, cause) {
  var tmp = IllegalArgumentException$IllegalArgumentException_init_$Init$_1(message, cause, objectCreate(protoOf(IllegalArgumentException)));
  captureStack(tmp, IllegalArgumentException$IllegalArgumentException_init_$Create$_1);
  return tmp;
}
function IllegalArgumentException() {
  captureStack(this, IllegalArgumentException);
}
function NoSuchElementException$NoSuchElementException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  NoSuchElementException.call($this);
  return $this;
}
function NoSuchElementException$NoSuchElementException_init_$Create$() {
  var tmp = NoSuchElementException$NoSuchElementException_init_$Init$(objectCreate(protoOf(NoSuchElementException)));
  captureStack(tmp, NoSuchElementException$NoSuchElementException_init_$Create$);
  return tmp;
}
function NoSuchElementException$NoSuchElementException_init_$Init$_0(message, $this) {
  RuntimeException$RuntimeException_init_$Init$_0(message, $this);
  NoSuchElementException.call($this);
  return $this;
}
function NoSuchElementException$NoSuchElementException_init_$Create$_0(message) {
  var tmp = NoSuchElementException$NoSuchElementException_init_$Init$_0(message, objectCreate(protoOf(NoSuchElementException)));
  captureStack(tmp, NoSuchElementException$NoSuchElementException_init_$Create$_0);
  return tmp;
}
function NoSuchElementException() {
  captureStack(this, NoSuchElementException);
}
function IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  IndexOutOfBoundsException.call($this);
  return $this;
}
function IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$() {
  var tmp = IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Init$(objectCreate(protoOf(IndexOutOfBoundsException)));
  captureStack(tmp, IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$);
  return tmp;
}
function IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Init$_0(message, $this) {
  RuntimeException$RuntimeException_init_$Init$_0(message, $this);
  IndexOutOfBoundsException.call($this);
  return $this;
}
function IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0(message) {
  var tmp = IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Init$_0(message, objectCreate(protoOf(IndexOutOfBoundsException)));
  captureStack(tmp, IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0);
  return tmp;
}
function IndexOutOfBoundsException() {
  captureStack(this, IndexOutOfBoundsException);
}
function IllegalStateException$IllegalStateException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  IllegalStateException.call($this);
  return $this;
}
function IllegalStateException$IllegalStateException_init_$Create$() {
  var tmp = IllegalStateException$IllegalStateException_init_$Init$(objectCreate(protoOf(IllegalStateException)));
  captureStack(tmp, IllegalStateException$IllegalStateException_init_$Create$);
  return tmp;
}
function IllegalStateException$IllegalStateException_init_$Init$_0(message, $this) {
  RuntimeException$RuntimeException_init_$Init$_0(message, $this);
  IllegalStateException.call($this);
  return $this;
}
function IllegalStateException$IllegalStateException_init_$Create$_0(message) {
  var tmp = IllegalStateException$IllegalStateException_init_$Init$_0(message, objectCreate(protoOf(IllegalStateException)));
  captureStack(tmp, IllegalStateException$IllegalStateException_init_$Create$_0);
  return tmp;
}
function IllegalStateException() {
  captureStack(this, IllegalStateException);
}
function RuntimeException$RuntimeException_init_$Init$($this) {
  Exception$Exception_init_$Init$($this);
  RuntimeException.call($this);
  return $this;
}
function RuntimeException$RuntimeException_init_$Create$() {
  var tmp = RuntimeException$RuntimeException_init_$Init$(objectCreate(protoOf(RuntimeException)));
  captureStack(tmp, RuntimeException$RuntimeException_init_$Create$);
  return tmp;
}
function RuntimeException$RuntimeException_init_$Init$_0(message, $this) {
  Exception$Exception_init_$Init$_0(message, $this);
  RuntimeException.call($this);
  return $this;
}
function RuntimeException$RuntimeException_init_$Create$_0(message) {
  var tmp = RuntimeException$RuntimeException_init_$Init$_0(message, objectCreate(protoOf(RuntimeException)));
  captureStack(tmp, RuntimeException$RuntimeException_init_$Create$_0);
  return tmp;
}
function RuntimeException$RuntimeException_init_$Init$_1(message, cause, $this) {
  Exception$Exception_init_$Init$_1(message, cause, $this);
  RuntimeException.call($this);
  return $this;
}
function RuntimeException() {
  captureStack(this, RuntimeException);
}
function Exception$Exception_init_$Init$($this) {
  extendThrowable($this);
  Exception.call($this);
  return $this;
}
function Exception$Exception_init_$Create$() {
  var tmp = Exception$Exception_init_$Init$(objectCreate(protoOf(Exception)));
  captureStack(tmp, Exception$Exception_init_$Create$);
  return tmp;
}
function Exception$Exception_init_$Init$_0(message, $this) {
  extendThrowable($this, message);
  Exception.call($this);
  return $this;
}
function Exception$Exception_init_$Init$_1(message, cause, $this) {
  extendThrowable($this, message, cause);
  Exception.call($this);
  return $this;
}
function Exception() {
  captureStack(this, Exception);
}
function ConcurrentModificationException$ConcurrentModificationException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  ConcurrentModificationException.call($this);
  return $this;
}
function ConcurrentModificationException$ConcurrentModificationException_init_$Create$() {
  var tmp = ConcurrentModificationException$ConcurrentModificationException_init_$Init$(objectCreate(protoOf(ConcurrentModificationException)));
  captureStack(tmp, ConcurrentModificationException$ConcurrentModificationException_init_$Create$);
  return tmp;
}
function ConcurrentModificationException$ConcurrentModificationException_init_$Init$_0(message, $this) {
  RuntimeException$RuntimeException_init_$Init$_0(message, $this);
  ConcurrentModificationException.call($this);
  return $this;
}
function ConcurrentModificationException$ConcurrentModificationException_init_$Create$_0(message) {
  var tmp = ConcurrentModificationException$ConcurrentModificationException_init_$Init$_0(message, objectCreate(protoOf(ConcurrentModificationException)));
  captureStack(tmp, ConcurrentModificationException$ConcurrentModificationException_init_$Create$_0);
  return tmp;
}
function ConcurrentModificationException() {
  captureStack(this, ConcurrentModificationException);
}
function ArithmeticException$ArithmeticException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  ArithmeticException.call($this);
  return $this;
}
function ArithmeticException$ArithmeticException_init_$Create$() {
  var tmp = ArithmeticException$ArithmeticException_init_$Init$(objectCreate(protoOf(ArithmeticException)));
  captureStack(tmp, ArithmeticException$ArithmeticException_init_$Create$);
  return tmp;
}
function ArithmeticException$ArithmeticException_init_$Init$_0(message, $this) {
  RuntimeException$RuntimeException_init_$Init$_0(message, $this);
  ArithmeticException.call($this);
  return $this;
}
function ArithmeticException$ArithmeticException_init_$Create$_0(message) {
  var tmp = ArithmeticException$ArithmeticException_init_$Init$_0(message, objectCreate(protoOf(ArithmeticException)));
  captureStack(tmp, ArithmeticException$ArithmeticException_init_$Create$_0);
  return tmp;
}
function ArithmeticException() {
  captureStack(this, ArithmeticException);
}
function NumberFormatException$NumberFormatException_init_$Init$($this) {
  IllegalArgumentException$IllegalArgumentException_init_$Init$($this);
  NumberFormatException.call($this);
  return $this;
}
function NumberFormatException$NumberFormatException_init_$Create$() {
  var tmp = NumberFormatException$NumberFormatException_init_$Init$(objectCreate(protoOf(NumberFormatException)));
  captureStack(tmp, NumberFormatException$NumberFormatException_init_$Create$);
  return tmp;
}
function NumberFormatException$NumberFormatException_init_$Init$_0(message, $this) {
  IllegalArgumentException$IllegalArgumentException_init_$Init$_0(message, $this);
  NumberFormatException.call($this);
  return $this;
}
function NumberFormatException$NumberFormatException_init_$Create$_0(message) {
  var tmp = NumberFormatException$NumberFormatException_init_$Init$_0(message, objectCreate(protoOf(NumberFormatException)));
  captureStack(tmp, NumberFormatException$NumberFormatException_init_$Create$_0);
  return tmp;
}
function NumberFormatException() {
  captureStack(this, NumberFormatException);
}
function Error$Error_init_$Init$($this) {
  extendThrowable($this);
  Error_0.call($this);
  return $this;
}
function Error$Error_init_$Create$() {
  var tmp = Error$Error_init_$Init$(objectCreate(protoOf(Error_0)));
  captureStack(tmp, Error$Error_init_$Create$);
  return tmp;
}
function Error$Error_init_$Init$_0(message, $this) {
  extendThrowable($this, message);
  Error_0.call($this);
  return $this;
}
function Error$Error_init_$Init$_1(message, cause, $this) {
  extendThrowable($this, message, cause);
  Error_0.call($this);
  return $this;
}
function Error_0() {
  captureStack(this, Error_0);
}
function NoClassDefFoundError$NoClassDefFoundError_init_$Init$(message, $this) {
  Error$Error_init_$Init$_0(message, $this);
  NoClassDefFoundError.call($this);
  return $this;
}
function NoClassDefFoundError$NoClassDefFoundError_init_$Create$(message) {
  var tmp = NoClassDefFoundError$NoClassDefFoundError_init_$Init$(message, objectCreate(protoOf(NoClassDefFoundError)));
  captureStack(tmp, NoClassDefFoundError$NoClassDefFoundError_init_$Create$);
  return tmp;
}
function NoClassDefFoundError() {
  captureStack(this, NoClassDefFoundError);
}
function ExceptionInInitializerError$ExceptionInInitializerError_init_$Init$(cause, $this) {
  Error$Error_init_$Init$_1(null, cause, $this);
  ExceptionInInitializerError.call($this);
  return $this;
}
function ExceptionInInitializerError$ExceptionInInitializerError_init_$Create$(cause) {
  var tmp = ExceptionInInitializerError$ExceptionInInitializerError_init_$Init$(cause, objectCreate(protoOf(ExceptionInInitializerError)));
  captureStack(tmp, ExceptionInInitializerError$ExceptionInInitializerError_init_$Create$);
  return tmp;
}
function ExceptionInInitializerError() {
  captureStack(this, ExceptionInInitializerError);
}
function NullPointerException$NullPointerException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  NullPointerException.call($this);
  return $this;
}
function NullPointerException$NullPointerException_init_$Create$() {
  var tmp = NullPointerException$NullPointerException_init_$Init$(objectCreate(protoOf(NullPointerException)));
  captureStack(tmp, NullPointerException$NullPointerException_init_$Create$);
  return tmp;
}
function NullPointerException() {
  captureStack(this, NullPointerException);
}
function ClassCastException$ClassCastException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  ClassCastException.call($this);
  return $this;
}
function ClassCastException$ClassCastException_init_$Create$() {
  var tmp = ClassCastException$ClassCastException_init_$Init$(objectCreate(protoOf(ClassCastException)));
  captureStack(tmp, ClassCastException$ClassCastException_init_$Create$);
  return tmp;
}
function ClassCastException() {
  captureStack(this, ClassCastException);
}
function staticInitializationFailure(reason, className) {
  if (reason instanceof Error_0)
    throw reason;
  else {
    if (reason == null) {
      var tmp;
      if (className == null) {
        tmp = null;
      } else {
        // Inline function 'kotlin.let' call
        tmp = 'class ' + className;
      }
      var tmp2_elvis_lhs = tmp;
      var message = 'Could not initialize ' + (tmp2_elvis_lhs == null ? 'file' : tmp2_elvis_lhs);
      throw NoClassDefFoundError$NoClassDefFoundError_init_$Create$(message);
    } else {
      throw ExceptionInInitializerError$ExceptionInInitializerError_init_$Create$(reason);
    }
  }
}
function isWhitespace(_this__u8e3s4) {
  // Inline function 'kotlin.code' call
  var tmp$ret$0 = Char$toInt_impl_972ymf(_this__u8e3s4);
  return isWhitespaceImpl(tmp$ret$0);
}
function isDigit(_this__u8e3s4) {
  if (Char$__init__impl__fq95zl(48) <= _this__u8e3s4 ? _this__u8e3s4 <= Char$__init__impl__fq95zl(57) : false) {
    return true;
  }
  if (Char$compareTo_impl_dm7mnv(_this__u8e3s4, Char$__init__impl__fq95zl(128)) < 0) {
    return false;
  }
  // Inline function 'kotlin.code' call
  var tmp$ret$0 = Char$toInt_impl_972ymf(_this__u8e3s4);
  return isDigitImpl(tmp$ret$0);
}
function isLetter(_this__u8e3s4) {
  if ((Char$__init__impl__fq95zl(97) <= _this__u8e3s4 ? _this__u8e3s4 <= Char$__init__impl__fq95zl(122) : false) || (Char$__init__impl__fq95zl(65) <= _this__u8e3s4 ? _this__u8e3s4 <= Char$__init__impl__fq95zl(90) : false)) {
    return true;
  }
  if (Char$compareTo_impl_dm7mnv(_this__u8e3s4, Char$__init__impl__fq95zl(128)) < 0) {
    return false;
  }
  // Inline function 'kotlin.code' call
  var tmp$ret$0 = Char$toInt_impl_972ymf(_this__u8e3s4);
  return isLetterImpl(tmp$ret$0);
}
function isLetterImpl(code) {
  return !(getLetterType(code) === 0);
}
function indexOf(_this__u8e3s4, element) {
  if (element == null) {
    var inductionVariable = 0;
    var last = _this__u8e3s4.length - 1 | 0;
    if (inductionVariable <= last)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        if (_this__u8e3s4[index] == null) {
          return index;
        }
      }
       while (inductionVariable <= last);
  } else {
    var inductionVariable_0 = 0;
    var last_0 = _this__u8e3s4.length - 1 | 0;
    if (inductionVariable_0 <= last_0)
      do {
        var index_0 = inductionVariable_0;
        inductionVariable_0 = inductionVariable_0 + 1 | 0;
        if (equals(element, _this__u8e3s4[index_0])) {
          return index_0;
        }
      }
       while (inductionVariable_0 <= last_0);
  }
  return -1;
}
function get_lastIndex(_this__u8e3s4) {
  return _this__u8e3s4.length - 1 | 0;
}
function joinToString(_this__u8e3s4, separator, prefix, postfix, limit, truncated, transform) {
  separator = separator === VOID ? ', ' : separator;
  prefix = prefix === VOID ? '' : prefix;
  postfix = postfix === VOID ? '' : postfix;
  limit = limit === VOID ? -1 : limit;
  truncated = truncated === VOID ? '...' : truncated;
  transform = transform === VOID ? null : transform;
  return joinTo(_this__u8e3s4, StringBuilder$StringBuilder_init_$Create$_0(), separator, prefix, postfix, limit, truncated, transform).toString();
}
function joinTo(_this__u8e3s4, buffer, separator, prefix, postfix, limit, truncated, transform) {
  separator = separator === VOID ? ', ' : separator;
  prefix = prefix === VOID ? '' : prefix;
  postfix = postfix === VOID ? '' : postfix;
  limit = limit === VOID ? -1 : limit;
  truncated = truncated === VOID ? '...' : truncated;
  transform = transform === VOID ? null : transform;
  buffer.g(prefix);
  var count = 0;
  var inductionVariable = 0;
  var last = _this__u8e3s4.length;
  $l$loop: while (inductionVariable < last) {
    var element = _this__u8e3s4[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    count = count + 1 | 0;
    if (count > 1) {
      buffer.g(separator);
    }
    if (limit < 0 || count <= limit) {
      appendElement(buffer, element, transform);
    } else
      break $l$loop;
  }
  if (limit >= 0 && count > limit) {
    buffer.g(truncated);
  }
  buffer.g(postfix);
  return buffer;
}
function contains(_this__u8e3s4, element) {
  return indexOf(_this__u8e3s4, element) >= 0;
}
function filterNotNull(_this__u8e3s4) {
  return filterNotNullTo(_this__u8e3s4, ArrayList$ArrayList_init_$Create$());
}
function single(_this__u8e3s4) {
  switch (_this__u8e3s4.length) {
    case 0:
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0('Array is empty.');
    case 1:
      var tmp = _this__u8e3s4[0];
      break;
    default:
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Array has more than one element.');
  }
  return tmp;
}
function filterNotNullTo(_this__u8e3s4, destination) {
  var inductionVariable = 0;
  var last = _this__u8e3s4.length;
  while (inductionVariable < last) {
    var element = _this__u8e3s4[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    if (!(element == null)) {
      destination.h(element);
    }
  }
  return destination;
}
function toCollection(_this__u8e3s4, destination) {
  var inductionVariable = 0;
  var last = _this__u8e3s4.length;
  while (inductionVariable < last) {
    var item = _this__u8e3s4[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    destination.h(item);
  }
  return destination;
}
function contains_0(_this__u8e3s4, element) {
  return indexOf_0(_this__u8e3s4, element) >= 0;
}
function indexOf_0(_this__u8e3s4, element) {
  var inductionVariable = 0;
  var last = _this__u8e3s4.length - 1 | 0;
  if (inductionVariable <= last)
    do {
      var index = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      if (element === _this__u8e3s4[index]) {
        return index;
      }
    }
     while (inductionVariable <= last);
  return -1;
}
function joinToString_0(_this__u8e3s4, separator, prefix, postfix, limit, truncated, transform) {
  separator = separator === VOID ? ', ' : separator;
  prefix = prefix === VOID ? '' : prefix;
  postfix = postfix === VOID ? '' : postfix;
  limit = limit === VOID ? -1 : limit;
  truncated = truncated === VOID ? '...' : truncated;
  transform = transform === VOID ? null : transform;
  return joinTo_0(_this__u8e3s4, StringBuilder$StringBuilder_init_$Create$_0(), separator, prefix, postfix, limit, truncated, transform).toString();
}
function joinTo_0(_this__u8e3s4, buffer, separator, prefix, postfix, limit, truncated, transform) {
  separator = separator === VOID ? ', ' : separator;
  prefix = prefix === VOID ? '' : prefix;
  postfix = postfix === VOID ? '' : postfix;
  limit = limit === VOID ? -1 : limit;
  truncated = truncated === VOID ? '...' : truncated;
  transform = transform === VOID ? null : transform;
  buffer.g(prefix);
  var count = 0;
  var _iterator__ex2g4s = _this__u8e3s4.i();
  $l$loop: while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    count = count + 1 | 0;
    if (count > 1) {
      buffer.g(separator);
    }
    if (limit < 0 || count <= limit) {
      appendElement(buffer, element, transform);
    } else
      break $l$loop;
  }
  if (limit >= 0 && count > limit) {
    buffer.g(truncated);
  }
  buffer.g(postfix);
  return buffer;
}
function toSet(_this__u8e3s4) {
  if (isInterface(_this__u8e3s4, Collection)) {
    switch (_this__u8e3s4.l()) {
      case 0:
        var tmp = emptySet();
        break;
      case 1:
        var tmp_0;
        if (isInterface(_this__u8e3s4, KtList)) {
          tmp_0 = _this__u8e3s4.m(0);
        } else {
          tmp_0 = _this__u8e3s4.i().k();
        }

        tmp = setOf(tmp_0);
        break;
      default:
        tmp = toCollection_0(_this__u8e3s4, LinkedHashSet$LinkedHashSet_init_$Create$_1(mapCapacity(_this__u8e3s4.l())));
        break;
    }
    return tmp;
  }
  return optimizeReadOnlySet(toCollection_0(_this__u8e3s4, LinkedHashSet$LinkedHashSet_init_$Create$()));
}
function sorted(_this__u8e3s4) {
  if (isInterface(_this__u8e3s4, Collection)) {
    if (_this__u8e3s4.l() <= 1)
      return toList(_this__u8e3s4);
    // Inline function 'kotlin.collections.toTypedArray' call
    var tmp = copyToArray(_this__u8e3s4);
    // Inline function 'kotlin.apply' call
    var this_0 = isArray(tmp) ? tmp : THROW_CCE();
    sort(this_0);
    return asList(this_0);
  }
  // Inline function 'kotlin.apply' call
  var this_1 = toMutableList(_this__u8e3s4);
  sort_0(this_1);
  return this_1;
}
function first(_this__u8e3s4) {
  if (_this__u8e3s4.n())
    throw NoSuchElementException$NoSuchElementException_init_$Create$_0('List is empty.');
  return _this__u8e3s4.m(0);
}
function dropLast(_this__u8e3s4, n) {
  // Inline function 'kotlin.require' call
  if (!(n >= 0)) {
    var message = 'Requested element count ' + n + ' is less than zero.';
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  return take(_this__u8e3s4, coerceAtLeast(_this__u8e3s4.l() - n | 0, 0));
}
function last(_this__u8e3s4) {
  if (_this__u8e3s4.n())
    throw NoSuchElementException$NoSuchElementException_init_$Create$_0('List is empty.');
  return _this__u8e3s4.m(get_lastIndex_0(_this__u8e3s4));
}
function distinct(_this__u8e3s4) {
  return toList(toMutableSet(_this__u8e3s4));
}
function plus(_this__u8e3s4, elements) {
  if (isInterface(elements, Collection)) {
    var result = ArrayList$ArrayList_init_$Create$_0(_this__u8e3s4.l() + elements.l() | 0);
    result.r(_this__u8e3s4);
    result.r(elements);
    return result;
  } else {
    var result_0 = ArrayList$ArrayList_init_$Create$_1(_this__u8e3s4);
    addAll(result_0, elements);
    return result_0;
  }
}
function toIntArray(_this__u8e3s4) {
  var result = new Int32Array(_this__u8e3s4.l());
  var index = 0;
  var _iterator__ex2g4s = _this__u8e3s4.i();
  while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    var _unary__edvuaz = index;
    index = _unary__edvuaz + 1 | 0;
    result[_unary__edvuaz] = element;
  }
  return result;
}
function toCollection_0(_this__u8e3s4, destination) {
  var _iterator__ex2g4s = _this__u8e3s4.i();
  while (_iterator__ex2g4s.j()) {
    var item = _iterator__ex2g4s.k();
    destination.h(item);
  }
  return destination;
}
function toList(_this__u8e3s4) {
  if (isInterface(_this__u8e3s4, Collection)) {
    switch (_this__u8e3s4.l()) {
      case 0:
        var tmp = emptyList();
        break;
      case 1:
        var tmp_0;
        if (isInterface(_this__u8e3s4, KtList)) {
          tmp_0 = _this__u8e3s4.m(0);
        } else {
          tmp_0 = _this__u8e3s4.i().k();
        }

        tmp = listOf(tmp_0);
        break;
      default:
        tmp = toMutableList_0(_this__u8e3s4);
        break;
    }
    return tmp;
  }
  return optimizeReadOnlyList(toMutableList(_this__u8e3s4));
}
function toMutableList(_this__u8e3s4) {
  if (isInterface(_this__u8e3s4, Collection))
    return toMutableList_0(_this__u8e3s4);
  return toCollection_0(_this__u8e3s4, ArrayList$ArrayList_init_$Create$());
}
function take(_this__u8e3s4, n) {
  // Inline function 'kotlin.require' call
  if (!(n >= 0)) {
    var message = 'Requested element count ' + n + ' is less than zero.';
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  if (n === 0)
    return emptyList();
  if (isInterface(_this__u8e3s4, Collection)) {
    if (n >= _this__u8e3s4.l())
      return toList(_this__u8e3s4);
    if (n === 1)
      return listOf(first_0(_this__u8e3s4));
  }
  var count = 0;
  var list = ArrayList$ArrayList_init_$Create$_0(n);
  var _iterator__ex2g4s = _this__u8e3s4.i();
  $l$loop: while (_iterator__ex2g4s.j()) {
    var item = _iterator__ex2g4s.k();
    list.h(item);
    count = count + 1 | 0;
    if (count === n)
      break $l$loop;
  }
  return optimizeReadOnlyList(list);
}
function toMutableSet(_this__u8e3s4) {
  var tmp;
  if (isInterface(_this__u8e3s4, Collection)) {
    tmp = LinkedHashSet$LinkedHashSet_init_$Create$_0(_this__u8e3s4);
  } else {
    tmp = toCollection_0(_this__u8e3s4, LinkedHashSet$LinkedHashSet_init_$Create$());
  }
  return tmp;
}
function toMutableList_0(_this__u8e3s4) {
  return ArrayList$ArrayList_init_$Create$_1(_this__u8e3s4);
}
function first_0(_this__u8e3s4) {
  if (isInterface(_this__u8e3s4, KtList))
    return first(_this__u8e3s4);
  else {
    var iterator = _this__u8e3s4.i();
    if (!iterator.j())
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0('Collection is empty.');
    return iterator.k();
  }
}
function asSequence(_this__u8e3s4) {
  // Inline function 'kotlin.sequences.Sequence' call
  return new asSequence$$inlined$Sequence$1(_this__u8e3s4);
}
function asSequence$$inlined$Sequence$1($this_asSequence) {
  this.s_1 = $this_asSequence;
}
protoOf(asSequence$$inlined$Sequence$1).i = function () {
  return this.s_1.i();
};
function until(_this__u8e3s4, to) {
  if (to <= -2147483648)
    return IntRange$Companion$getInstance().t_1;
  return numberRangeToNumber(_this__u8e3s4, to - 1 | 0);
}
function downTo(_this__u8e3s4, to) {
  return IntProgression$Companion$instance.u(_this__u8e3s4, to, -1);
}
function coerceAtMost(_this__u8e3s4, maximumValue) {
  return _this__u8e3s4 > maximumValue ? maximumValue : _this__u8e3s4;
}
function coerceAtLeast(_this__u8e3s4, minimumValue) {
  return _this__u8e3s4 < minimumValue ? minimumValue : _this__u8e3s4;
}
function coerceIn(_this__u8e3s4, minimumValue, maximumValue) {
  if (minimumValue > maximumValue)
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Cannot coerce value to an empty range: maximum ' + maximumValue + ' is less than minimum ' + minimumValue + '.');
  if (_this__u8e3s4 < minimumValue)
    return minimumValue;
  if (_this__u8e3s4 > maximumValue)
    return maximumValue;
  return _this__u8e3s4;
}
function asIterable(_this__u8e3s4) {
  // Inline function 'kotlin.collections.Iterable' call
  return new asIterable$$inlined$Iterable$1(_this__u8e3s4);
}
function take_0(_this__u8e3s4, n) {
  // Inline function 'kotlin.require' call
  if (!(n >= 0)) {
    var message = 'Requested element count ' + n + ' is less than zero.';
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  var tmp;
  if (n === 0) {
    tmp = emptySequence();
  } else {
    if (isInterface(_this__u8e3s4, DropTakeSequence)) {
      tmp = _this__u8e3s4.v(n);
    } else {
      tmp = new TakeSequence(_this__u8e3s4, n);
    }
  }
  return tmp;
}
function map(_this__u8e3s4, transform) {
  return new TransformingSequence(_this__u8e3s4, transform);
}
function asIterable$$inlined$Iterable$1($this_asIterable) {
  this.w_1 = $this_asIterable;
}
protoOf(asIterable$$inlined$Iterable$1).i = function () {
  return this.w_1.i();
};
function last_0(_this__u8e3s4) {
  // Inline function 'kotlin.text.isEmpty' call
  if (charSequenceLength(_this__u8e3s4) === 0)
    throw NoSuchElementException$NoSuchElementException_init_$Create$_0('Char sequence is empty.');
  return charSequenceGet(_this__u8e3s4, get_lastIndex_1(_this__u8e3s4));
}
function first_1(_this__u8e3s4) {
  // Inline function 'kotlin.text.isEmpty' call
  if (charSequenceLength(_this__u8e3s4) === 0)
    throw NoSuchElementException$NoSuchElementException_init_$Create$_0('Char sequence is empty.');
  return charSequenceGet(_this__u8e3s4, 0);
}
var Char$Companion$instance;
function Char$Companion$getInstance() {
  Char$static_init();
  return Char$Companion$instance;
}
var Char$static_init_state;
function Char$static_init() {
  var state = Char$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(Char);
  }
  Char$static_init_state = 0;
  try {
    if (Char$Companion$instance == null)
      new Char$Companion();
  } catch ($p) {
    var reason = $p;
    Char$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
function Char$__init__impl__fq95zl(value) {
  Char$static_init();
  return value;
}
function Char$_get_value__jhhj6a($this) {
  return $this;
}
function Char$compareTo_impl_dm7mnv($this, other) {
  return Char$_get_value__jhhj6a($this) - Char$_get_value__jhhj6a(other) | 0;
}
function Char$compareTo_impl_dm7mnv_0($this, other) {
  var tmp = ensureNotNull(other);
  return Char$compareTo_impl_dm7mnv($this.x_1, tmp instanceof Char ? tmp.x_1 : THROW_CCE());
}
function Char$minus_impl_uffpsb($this, other) {
  return Char$_get_value__jhhj6a($this) - Char$_get_value__jhhj6a(other) | 0;
}
function Char$toInt_impl_972ymf($this) {
  return Char$_get_value__jhhj6a($this);
}
function toString($this) {
  // Inline function 'kotlin.js.unsafeCast' call
  return String.fromCharCode(Char$_get_value__jhhj6a($this));
}
function Char$equals_impl_ep056o($this, other) {
  if (!(other instanceof Char))
    return false;
  return Char$_get_value__jhhj6a($this) === Char$_get_value__jhhj6a(other.x_1);
}
function Char$hashCode_impl_sv5zx8($this) {
  return Char$_get_value__jhhj6a($this);
}
function Char$Companion() {
  Char$Companion$instance = this;
  this.y_1 = Char$__init__impl__fq95zl(0);
  this.z_1 = Char$__init__impl__fq95zl(65535);
  this.a1_1 = Char$__init__impl__fq95zl(55296);
  this.b1_1 = Char$__init__impl__fq95zl(56319);
  this.c1_1 = Char$__init__impl__fq95zl(56320);
  this.d1_1 = Char$__init__impl__fq95zl(57343);
  this.e1_1 = Char$__init__impl__fq95zl(55296);
  this.f1_1 = Char$__init__impl__fq95zl(57343);
  this.g1_1 = 2;
  this.h1_1 = 16;
}
function Char(value) {
  Char$Companion$getInstance();
  this.x_1 = value;
}
protoOf(Char).i1 = function (other) {
  return Char$compareTo_impl_dm7mnv(this.x_1, other);
};
protoOf(Char).d = function (other) {
  return Char$compareTo_impl_dm7mnv_0(this, other);
};
protoOf(Char).toString = function () {
  return toString(this.x_1);
};
protoOf(Char).equals = function (other) {
  return Char$equals_impl_ep056o(this.x_1, other);
};
protoOf(Char).hashCode = function () {
  return Char$hashCode_impl_sv5zx8(this.x_1);
};
function Collection() {
}
function KtSet() {
}
function KtList() {
}
function Map$Entry() {
}
function KtMap() {
}
var Enum$Companion$instance;
function Enum$Companion() {
}
function Enum(name, ordinal) {
  this.s1_1 = name;
  this.t1_1 = ordinal;
}
protoOf(Enum).u1 = function (other) {
  return compareTo(this.t1_1, other.t1_1);
};
protoOf(Enum).d = function (other) {
  var tmp = ensureNotNull(other);
  return this.u1(tmp instanceof Enum ? tmp : THROW_CCE());
};
protoOf(Enum).equals = function (other) {
  return this === other;
};
protoOf(Enum).hashCode = function () {
  return identityHashCode(this);
};
protoOf(Enum).toString = function () {
  return this.s1_1;
};
function toString_0(_this__u8e3s4) {
  var tmp1_elvis_lhs = _this__u8e3s4 == null ? null : toString_1(_this__u8e3s4);
  return tmp1_elvis_lhs == null ? 'null' : tmp1_elvis_lhs;
}
var Long$Companion$instance;
function Long$Companion$getInstance() {
  Long$static_init();
  return Long$Companion$instance;
}
var Long$static_init_state;
function Long$static_init() {
  var state = Long$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(Long);
  }
  Long$static_init_state = 0;
  try {
    if (Long$Companion$instance == null)
      new Long$Companion();
  } catch ($p) {
    var reason = $p;
    Long$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
function Long$Companion() {
  Long$Companion$instance = this;
  this.v1_1 = new Long(0, -2147483648);
  this.w1_1 = new Long(-1, 2147483647);
  this.x1_1 = 8;
  this.y1_1 = 64;
}
function Long(low, high) {
  Long$Companion$getInstance();
  Long$static_init();
  Number_0.call(this);
  this.z1_1 = low;
  this.a2_1 = high;
}
protoOf(Long).b2 = function (other) {
  return compare(this, other);
};
protoOf(Long).d = function (other) {
  var tmp = ensureNotNull(other);
  return this.b2(tmp instanceof Long ? tmp : THROW_CCE());
};
protoOf(Long).toString = function () {
  return toStringImpl(this, 10);
};
protoOf(Long).equals = function (other) {
  var tmp;
  if (other instanceof Long) {
    tmp = equalsLong(this, other);
  } else {
    tmp = false;
  }
  return tmp;
};
protoOf(Long).hashCode = function () {
  return hashCode(this);
};
protoOf(Long).valueOf = function () {
  return toNumber(this);
};
function FunctionAdapter() {
}
function charArrayOf(arr) {
  var tmp0 = 'CharArray';
  // Inline function 'withType' call
  var array = new Uint16Array(arr);
  array.$type$ = tmp0;
  // Inline function 'kotlin.js.unsafeCast' call
  return array;
}
function get_buf() {
  _init_properties_bitUtils_kt__nfcg4k();
  return buf;
}
var buf;
function get_bufFloat64() {
  _init_properties_bitUtils_kt__nfcg4k();
  return bufFloat64;
}
var bufFloat64;
var bufFloat32;
function get_bufInt32() {
  _init_properties_bitUtils_kt__nfcg4k();
  return bufInt32;
}
var bufInt32;
function get_lowIndex() {
  _init_properties_bitUtils_kt__nfcg4k();
  return lowIndex;
}
var lowIndex;
function get_highIndex() {
  _init_properties_bitUtils_kt__nfcg4k();
  return highIndex;
}
var highIndex;
function getNumberHashCode(obj) {
  _init_properties_bitUtils_kt__nfcg4k();
  var value = isNaN_0(obj) ? NaN : obj;
  // Inline function 'kotlin.js.jsBitwiseOr' call
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  if ((value | 0) === value) {
    return numberToInt(value);
  }
  get_bufFloat64()[0] = value;
  return imul_0(get_bufInt32()[get_highIndex()], 31) + get_bufInt32()[get_lowIndex()] | 0;
}
var properties_initialized_bitUtils_kt_i2bo3e;
function _init_properties_bitUtils_kt__nfcg4k() {
  var state = properties_initialized_bitUtils_kt_i2bo3e;
  if (!state)
    return Unit$instance;
  if (state === 2)
    staticInitializationFailureWithClassName();
  properties_initialized_bitUtils_kt_i2bo3e = 0;
  try {
    buf = new ArrayBuffer(8);
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    bufFloat64 = new Float64Array(get_buf());
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    bufFloat32 = new Float32Array(get_buf());
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    bufInt32 = new Int32Array(get_buf());
    // Inline function 'kotlin.run' call
    get_bufFloat64()[0] = -1.0;
    lowIndex = !(get_bufInt32()[0] === 0) ? 1 : 0;
    highIndex = 1 - get_lowIndex() | 0;
  } catch ($p) {
    var reason = $p;
    properties_initialized_bitUtils_kt_i2bo3e = 2;
    staticInitializationFailure(reason);
  }
}
var ToStringTable;
function compare(_this__u8e3s4, other) {
  if (_this__u8e3s4.a2_1 === other.a2_1) {
    return uintCompare(_this__u8e3s4.z1_1, other.z1_1);
  } else {
    return _this__u8e3s4.a2_1 < other.a2_1 ? -1 : 1;
  }
}
function convertToInt(_this__u8e3s4) {
  return _this__u8e3s4.z1_1;
}
function toNumber(_this__u8e3s4) {
  // Inline function 'kotlin.uintToDouble' call
  return _this__u8e3s4.a2_1 * 4.294967296E9 + (_this__u8e3s4.z1_1 >>> 0);
}
function toStringImpl(_this__u8e3s4, radix) {
  var low = _this__u8e3s4.z1_1;
  var high = _this__u8e3s4.a2_1;
  if (low >> 31 === high) {
    // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
    return low.toString(radix);
  } else if (((high ^ high >> 10) & -2097152) === 0) {
    // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
    return toNumber(_this__u8e3s4).toString(radix);
  } else {
    if (high >= 0) {
      return ulongToStringLarge(_this__u8e3s4, radix);
    } else {
      return '-' + ulongToStringLarge(negate(_this__u8e3s4), radix);
    }
  }
}
function equalsLong(_this__u8e3s4, other) {
  // Inline function 'kotlin.js.internal.boxedLong.bothZero' call
  return (_this__u8e3s4.a2_1 ^ other.a2_1 | _this__u8e3s4.z1_1 ^ other.z1_1) === 0;
}
function hashCode(l) {
  return l.z1_1 ^ l.a2_1;
}
function ToStringTableEntry(w, d, mHat, paddingZeros) {
  this.d2_1 = w;
  this.e2_1 = d;
  this.f2_1 = mHat;
  this.g2_1 = paddingZeros;
}
function makeToStringTable() {
  // Inline function 'kotlin.arrayOfNulls' call
  var r = Array(37);
  var inductionVariable = 2;
  if (inductionVariable <= 36)
    do {
      var base = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      var barrier = 1073741824 / base | 0;
      var d = base;
      var w = 1;
      var paddingZeros = '0';
      while (d <= barrier) {
        d = imul_0(d, base);
        w = w + 1 | 0;
        paddingZeros = paddingZeros + '0';
      }
      var mHat = 1.0 / d + 2.6469779601696886E-23;
      r[base] = new ToStringTableEntry(w, d, mHat, paddingZeros);
    }
     while (inductionVariable <= 36);
  return r;
}
function ulongToStringLarge(value, base) {
  var entry = ensureNotNull(ToStringTable[base]);
  var d = entry.e2_1;
  var aHat = ulongToDouble(value);
  // Inline function 'kotlin.math.floor' call
  var x = aHat * entry.f2_1;
  var qHat = Math.floor(x);
  var tmp = convertToInt(value);
  // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
  var tmp$ret$1 = qHat | 0;
  var rHat = tmp - imul_0(d, tmp$ret$1) | 0;
  if (rHat < 0) {
    qHat = qHat - 1.0;
    rHat = rHat + d | 0;
  }
  // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
  var qStr = qHat.toString(base);
  // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
  var rStr = rHat.toString(base);
  return qStr + substring(entry.g2_1, rStr.length) + rStr;
}
function negate(_this__u8e3s4) {
  var rlow = -_this__u8e3s4.z1_1 | 0;
  // Inline function 'kotlin.js.internal.boxedLong.boolToInt' call
  var rhigh = (-_this__u8e3s4.a2_1 | 0) - (!(rlow === 0) | 0) | 0;
  return new Long(rlow, rhigh);
}
function ulongToDouble(value) {
  var tmp0 = convertToInt(value);
  // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
  // Inline function 'kotlin.uintToDouble' call
  // Inline function 'kotlin.uintToDouble' call
  return (convertToInt(shiftRightUnsigned(value, 32)) >>> 0) * 4.294967296E9 + (tmp0 >>> 0);
}
function shiftRightUnsigned(_this__u8e3s4, numBits) {
  if ((numBits & 32) === 0) {
    return new Long(_this__u8e3s4.z1_1 >>> numBits | 0 | _this__u8e3s4.a2_1 << 1 << (31 - numBits | 0), _this__u8e3s4.a2_1 >>> numBits | 0);
  } else {
    return new Long(_this__u8e3s4.a2_1 >>> numBits | 0, 0);
  }
}
function isLongArray(a) {
  return isJsArray(a) && a.$type$ === 'LongArray';
}
function charSequenceGet(a, index) {
  var tmp;
  if (isString(a)) {
    tmp = charCodeAt(a, index);
  } else {
    tmp = a.b(index);
  }
  return tmp;
}
function isString(a) {
  return typeof a === 'string';
}
function charCodeAt(_this__u8e3s4, index) {
  // Inline function 'kotlin.js.asDynamic' call
  return _this__u8e3s4.charCodeAt(index);
}
function charSequenceLength(a) {
  var tmp;
  if (isString(a)) {
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    tmp = a.length;
  } else {
    tmp = a.a();
  }
  return tmp;
}
function charSequenceSubSequence(a, startIndex, endIndex) {
  var tmp;
  if (isString(a)) {
    tmp = substring_0(a, startIndex, endIndex);
  } else {
    tmp = a.c(startIndex, endIndex);
  }
  return tmp;
}
function arrayToString(array) {
  return joinToString(array, ', ', '[', ']', VOID, VOID, arrayToString$lambda);
}
function contentEqualsInternal(_this__u8e3s4, other) {
  // Inline function 'kotlin.js.asDynamic' call
  var a = _this__u8e3s4;
  // Inline function 'kotlin.js.asDynamic' call
  var b = other;
  if (a === b)
    return true;
  if (a == null || b == null || !isArrayish(b) || a.length != b.length)
    return false;
  var inductionVariable = 0;
  var last = a.length;
  if (inductionVariable < last)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      if (!equals(a[i], b[i])) {
        return false;
      }
    }
     while (inductionVariable < last);
  return true;
}
function contentHashCodeInternal(_this__u8e3s4) {
  // Inline function 'kotlin.js.asDynamic' call
  var a = _this__u8e3s4;
  if (a == null)
    return 0;
  var result = 1;
  var inductionVariable = 0;
  var last = a.length;
  if (inductionVariable < last)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      result = imul_0(result, 31) + hashCode_0(a[i]) | 0;
    }
     while (inductionVariable < last);
  return result;
}
function arrayToString$lambda(it) {
  return toString_1(it);
}
function compareTo(a, b) {
  switch (typeof a) {
    case 'number':
      var tmp;
      if (typeof b === 'number') {
        tmp = doubleCompareTo(a, b);
      } else {
        if (b instanceof Long) {
          tmp = doubleCompareTo(a, toNumber(b));
        } else {
          tmp = primitiveCompareTo(a, b);
        }
      }

      var tmp_0 = tmp;
      break;
    case 'string':
    case 'boolean':
    case 'bigint':
      tmp_0 = primitiveCompareTo(a, b);
      break;
    default:
      tmp_0 = compareToDoNotIntrinsicify(a, b);
      break;
  }
  return tmp_0;
}
function doubleCompareTo(a, b) {
  var tmp;
  if (a < b) {
    tmp = -1;
  } else if (a > b) {
    tmp = 1;
  } else if (a === b) {
    var tmp_0;
    if (a !== 0) {
      tmp_0 = 0;
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      var ia = 1 / a;
      var tmp_1;
      // Inline function 'kotlin.js.asDynamic' call
      if (ia === 1 / b) {
        tmp_1 = 0;
      } else {
        if (ia < 0) {
          tmp_1 = -1;
        } else {
          tmp_1 = 1;
        }
      }
      tmp_0 = tmp_1;
    }
    tmp = tmp_0;
  } else if (a !== a) {
    tmp = b !== b ? 0 : 1;
  } else {
    tmp = -1;
  }
  return tmp;
}
function primitiveCompareTo(a, b) {
  return a < b ? -1 : a > b ? 1 : 0;
}
function compareToDoNotIntrinsicify(a, b) {
  return a.d(b);
}
function identityHashCode(obj) {
  return getObjectHashCode(obj);
}
function objectCreate(proto) {
  proto = proto === VOID ? null : proto;
  return Object.create(proto);
}
function defineProp(obj, name, getter, setter, enumerable) {
  return Object.defineProperty(obj, name, {configurable: true, get: getter, set: setter, enumerable: enumerable});
}
function getObjectHashCode(obj) {
  // Inline function 'kotlin.js.jsIn' call
  if (!('kotlinHashCodeValue$' in obj)) {
    var hash = calculateRandomHash();
    var descriptor = new Object();
    descriptor.value = hash;
    descriptor.enumerable = false;
    Object.defineProperty(obj, 'kotlinHashCodeValue$', descriptor);
  }
  // Inline function 'kotlin.js.unsafeCast' call
  return obj['kotlinHashCodeValue$'];
}
function calculateRandomHash() {
  // Inline function 'kotlin.js.jsBitwiseOr' call
  return Math.random() * 4.294967296E9 | 0;
}
function toString_1(o) {
  var tmp;
  if (o == null) {
    tmp = 'null';
  } else if (isArrayish(o)) {
    tmp = '[...]';
  } else if (!(typeof o.toString === 'function')) {
    tmp = anyToString(o);
  } else {
    // Inline function 'kotlin.js.unsafeCast' call
    tmp = o.toString();
  }
  return tmp;
}
function anyToString(o) {
  return Object.prototype.toString.call(o);
}
function equals(obj1, obj2) {
  if (obj1 == null) {
    return obj2 == null;
  }
  if (obj2 == null) {
    return false;
  }
  if (typeof obj1 === 'object' && typeof obj1.equals === 'function') {
    return obj1.equals(obj2);
  }
  if (obj1 !== obj1) {
    return obj2 !== obj2;
  }
  if (typeof obj1 === 'number' && typeof obj2 === 'number') {
    var tmp;
    if (obj1 === obj2) {
      var tmp_0;
      if (obj1 !== 0) {
        tmp_0 = true;
      } else {
        // Inline function 'kotlin.js.asDynamic' call
        // Inline function 'kotlin.js.asDynamic' call
        tmp_0 = 1 / obj1 === 1 / obj2;
      }
      tmp = tmp_0;
    } else {
      tmp = false;
    }
    return tmp;
  }
  if (isCallableReference(obj1) && isCallableReference(obj2)) {
    if (obj1 === obj2)
      return true;
    if (obj1.$id != obj2.$id)
      return false;
    if (obj1.$flags != obj2.$flags)
      return false;
    if (obj1.$arity != obj2.$arity)
      return false;
    if (obj1.$bound == null && obj2.$bound == null)
      return true;
    if (obj1.$bound === obj2.$bound)
      return true;
    if (!isJsArray(obj1.$bound) || !isJsArray(obj2.$bound))
      return false;
    // Inline function 'kotlin.js.unsafeCast' call
    var bound1 = obj1.$bound;
    // Inline function 'kotlin.js.unsafeCast' call
    var bound2 = obj2.$bound;
    return contentEqualsInternal(bound1, bound2);
  }
  return obj1 === obj2;
}
function hashCode_0(obj) {
  if (obj == null)
    return 0;
  var typeOf = typeof obj;
  switch (typeOf) {
    case 'object':
      var tmp = 'function' === typeof obj.hashCode ? obj.hashCode() : getObjectHashCode(obj);
      break;
    case 'function':
      tmp = isCallableReference(obj) ? getCallableReferenceHashCode(obj) : getObjectHashCode(obj);
      break;
    case 'number':
      tmp = getNumberHashCode(obj);
      break;
    case 'boolean':
      // Inline function 'kotlin.js.unsafeCast' call

      tmp = getBooleanHashCode(obj);
      break;
    case 'string':
      tmp = getStringHashCode(String(obj));
      break;
    case 'bigint':
      // Inline function 'kotlin.js.unsafeCast' call

      tmp = getBigIntHashCode(obj);
      break;
    case 'symbol':
      tmp = getSymbolHashCode(obj);
      break;
    default:
      tmp = function () {
        throw new Error('Unexpected typeof `' + typeOf + '`');
      }();
      break;
  }
  return tmp;
}
function getCallableReferenceHashCode(obj) {
  // Inline function 'kotlin.js.unsafeCast' call
  var hash = obj.$flags;
  hash = imul_0(31, hash) + hashCode_0(obj.$id) | 0;
  var tmp = imul_0(31, hash);
  var tmp0_elvis_lhs = obj.$arity;
  // Inline function 'kotlin.js.unsafeCast' call
  hash = tmp + (tmp0_elvis_lhs == null ? -1 : tmp0_elvis_lhs) | 0;
  var bound = obj.$bound;
  if (bound != null && isJsArray(bound)) {
    // Inline function 'kotlin.js.unsafeCast' call
    var boundArray = bound;
    hash = imul_0(31, hash) + contentHashCodeInternal(boundArray) | 0;
  }
  return hash;
}
function getBooleanHashCode(value) {
  return value ? 1231 : 1237;
}
function getStringHashCode(str) {
  var hash = 0;
  var length = str.length;
  var inductionVariable = 0;
  var last = length - 1 | 0;
  if (inductionVariable <= last)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      // Inline function 'kotlin.js.asDynamic' call
      var code = str.charCodeAt(i);
      hash = imul_0(hash, 31) + code | 0;
    }
     while (!(i === last));
  return hash;
}
function getBigIntHashCode(value) {
  var shift32 = BigInt(32);
  var shift64 = BigInt(64);
  var mask = BigInt(4.294967295E9);
  var bigintZero = BigInt(0);
  var hashCode = 0;
  var bigNumber = value;
  var endValue = value < bigintZero ? BigInt(-1) : bigintZero;
  while (!(bigNumber === endValue)) {
    // Inline function 'kotlin.js.internal.and' call
    // Inline function 'kotlin.js.jsBitwiseAnd' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.internal.toNumber' call
    var this_0 = bigNumber & mask;
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var low = Number(this_0);
    // Inline function 'kotlin.js.internal.shr' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.internal.and' call
    // Inline function 'kotlin.js.jsBitwiseAnd' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.internal.toNumber' call
    var this_1 = bigNumber >> shift32 & mask;
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var high = Number(this_1);
    hashCode = hashCode ^ low ^ high;
    // Inline function 'kotlin.js.internal.shr' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    bigNumber = bigNumber >> shift64;
  }
  return hashCode;
}
function getSymbolHashCode(value) {
  var hashCodeMap = symbolIsSharable(value) ? getSymbolMap() : getSymbolWeakMap();
  var cachedHashCode = hashCodeMap.get(value);
  if (cachedHashCode !== VOID)
    return cachedHashCode;
  var hash = calculateRandomHash();
  hashCodeMap.set(value, hash);
  return hash;
}
function symbolIsSharable(symbol) {
  return Symbol.keyFor(symbol) != VOID;
}
function getSymbolMap() {
  if (symbolMap === VOID) {
    symbolMap = new Map();
  }
  return symbolMap;
}
function getSymbolWeakMap() {
  if (symbolWeakMap === VOID) {
    symbolWeakMap = new WeakMap();
  }
  return symbolWeakMap;
}
var symbolMap;
var symbolWeakMap;
function boxIntrinsic(x) {
  // Inline function 'kotlin.error' call
  var message = 'Should be lowered';
  throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
}
function unboxIntrinsic(x) {
  // Inline function 'kotlin.error' call
  var message = 'Should be lowered';
  throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
}
function captureStack(instance, constructorFunction) {
  if (Error.captureStackTrace != null) {
    Error.captureStackTrace(instance, constructorFunction);
  } else {
    // Inline function 'kotlin.js.asDynamic' call
    instance.stack = (new Error()).stack;
  }
}
function protoOf(constructor) {
  return constructor.prototype;
}
function defineMessage(message, cause) {
  var tmp;
  if (isUndefined(message)) {
    var tmp_0;
    if (isUndefined(cause)) {
      tmp_0 = message;
    } else {
      var tmp1_elvis_lhs = cause == null ? null : cause.toString();
      tmp_0 = tmp1_elvis_lhs == null ? VOID : tmp1_elvis_lhs;
    }
    tmp = tmp_0;
  } else {
    tmp = message == null ? VOID : message;
  }
  return tmp;
}
function isUndefined(value) {
  return value === VOID;
}
function extendThrowable(this_, message, cause) {
  defineFieldOnInstance(this_, 'message', defineMessage(message, cause));
  defineFieldOnInstance(this_, 'cause', cause);
  defineFieldOnInstance(this_, 'name', Object.getPrototypeOf(this_).constructor.name);
}
function defineFieldOnInstance(this_, name, value) {
  Object.defineProperty(this_, name, {configurable: true, writable: true, value: value});
}
function THROW_NPE() {
  throw NullPointerException$NullPointerException_init_$Create$();
}
function THROW_CCE() {
  throw ClassCastException$ClassCastException_init_$Create$();
}
function ensureNotNull(v) {
  var tmp;
  if (v == null) {
    THROW_NPE();
  } else {
    tmp = v;
  }
  return tmp;
}
function jsGenerateInterfaceSymbol() {
  return generateInterfaceSymbolById();
}
function createMetadata(kind, name, defaultConstructor, associatedObjectKey, associatedObjects, suspendArity) {
  var undef = VOID;
  return {kind: kind, simpleName: name, associatedObjectKey: associatedObjectKey, associatedObjects: associatedObjects, suspendArity: suspendArity, $kClass$: undef, defaultConstructor: defaultConstructor};
}
function initMetadataForClass(ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects) {
  var kind = 'class';
  initMetadataFor(kind, ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects);
}
function initMetadataFor(kind, ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects) {
  if (!(parent == null)) {
    ctor.prototype = Object.create(parent.prototype);
    ctor.prototype.constructor = ctor;
  }
  var metadata = createMetadata(kind, name, defaultConstructor, associatedObjectKey, associatedObjects, suspendArity);
  ctor.$metadata$ = metadata;
  var prototype = ctor.prototype;
  if (!(interfaces == null)) {
    var inductionVariable = 0;
    var last = interfaces.length;
    while (inductionVariable < last) {
      var i = interfaces[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      Object.assign(prototype, i.prototype);
      prototype[i.Symbol] = true;
    }
  }
  if (kind === 'interface') {
    ctor.Symbol = generateInterfaceSymbolById();
  }
}
function generateInterfaceSymbolById() {
  return '#__interface_' + generateInterfaceId();
}
function generateInterfaceId() {
  if (globalInterfaceId === VOID) {
    globalInterfaceId = 0;
  }
  // Inline function 'kotlin.js.unsafeCast' call
  globalInterfaceId = globalInterfaceId + 1 | 0;
  return globalInterfaceId;
}
var globalInterfaceId;
function initMetadataForObject(ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects) {
  var kind = 'object';
  initMetadataFor(kind, ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects);
}
function initMetadataForInterface(ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects) {
  var kind = 'interface';
  initMetadataFor(kind, ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects);
}
function initMetadataForLambda(ctor, parent, interfaces, suspendArity) {
  initMetadataForClass(ctor, 'Lambda', VOID, parent, interfaces, suspendArity);
}
function initMetadataForCoroutine(ctor, parent, interfaces, suspendArity) {
  initMetadataForClass(ctor, 'Coroutine', VOID, parent, interfaces, suspendArity);
}
function initMetadataForFunctionReference(ctor, parent, interfaces, suspendArity) {
  initMetadataForClass(ctor, 'FunctionReference', VOID, parent, interfaces, suspendArity);
}
function initMetadataForCompanion(ctor, parent, interfaces, suspendArity) {
  initMetadataForObject(ctor, 'Companion', VOID, parent, interfaces, suspendArity);
}
function numberToInt(a) {
  var tmp;
  if (a instanceof Long) {
    tmp = convertToInt(a);
  } else {
    tmp = doubleToInt(a);
  }
  return tmp;
}
function doubleToInt(a) {
  var tmp;
  if (a > 2147483647) {
    tmp = 2147483647;
  } else if (a < -2147483648) {
    tmp = -2147483648;
  } else {
    // Inline function 'kotlin.js.jsBitwiseOr' call
    tmp = a | 0;
  }
  return tmp;
}
function numberRangeToNumber(start, endInclusive) {
  return new IntRange(start, endInclusive);
}
function get_propertyRefClassMetadataCache() {
  _init_properties_reflectRuntime_kt__5r4uu3();
  return propertyRefClassMetadataCache;
}
var propertyRefClassMetadataCache;
function metadataObject() {
  _init_properties_reflectRuntime_kt__5r4uu3();
  return createMetadata('class');
}
function getPropertyCallableRef(name, paramCount, superType, getter, setter, linkageError) {
  _init_properties_reflectRuntime_kt__5r4uu3();
  getter.get = getter;
  getter.set = setter;
  getter.callableName = name;
  // Inline function 'kotlin.js.unsafeCast' call
  return getPropertyRefClass(getter, getKPropMetadata(paramCount, setter), superType);
}
function getPropertyRefClass(obj, metadata, superType) {
  _init_properties_reflectRuntime_kt__5r4uu3();
  obj.$metadata$ = metadata;
  obj.constructor = obj;
  var symbol = superType.Symbol;
  if (symbol != null) {
    // Inline function 'kotlin.js.asDynamic' call
    obj[symbol] = true;
  }
  Object.assign(obj, superType.prototype);
  return obj;
}
function getKPropMetadata(paramCount, setter) {
  _init_properties_reflectRuntime_kt__5r4uu3();
  return get_propertyRefClassMetadataCache()[paramCount][setter == null ? 0 : 1];
}
function constructCallableReference(callable, arity, flags, signatureId, name, bounds) {
  _init_properties_reflectRuntime_kt__5r4uu3();
  callable.callableName = name;
  callable.$flags = flags;
  callable.$arity = arity;
  callable.$id = signatureId;
  callable.$bound = bounds;
  return callable;
}
var properties_initialized_reflectRuntime_kt_inkhwd;
function _init_properties_reflectRuntime_kt__5r4uu3() {
  var state = properties_initialized_reflectRuntime_kt_inkhwd;
  if (!state)
    return Unit$instance;
  if (state === 2)
    staticInitializationFailureWithClassName();
  properties_initialized_reflectRuntime_kt_inkhwd = 0;
  try {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    propertyRefClassMetadataCache = [[metadataObject(), metadataObject()], [metadataObject(), metadataObject()], [metadataObject(), metadataObject()]];
  } catch ($p) {
    var reason = $p;
    properties_initialized_reflectRuntime_kt_inkhwd = 2;
    staticInitializationFailure(reason);
  }
}
function staticInitializationFailureWithClassName(ctor) {
  var tmp1_safe_receiver = ctor == null ? null : ctor.$metadata$;
  staticInitializationFailure(null, tmp1_safe_receiver == null ? null : tmp1_safe_receiver.simpleName);
}
function isArrayish(o) {
  return isJsArray(o) || isView(o);
}
function isJsArray(obj) {
  // Inline function 'kotlin.js.unsafeCast' call
  return Array.isArray(obj);
}
function isCallableReference(value) {
  return typeof value === 'function' && value.$flags != null && value.$arity != null;
}
function isInterface(obj, iface) {
  return obj[iface.Symbol] === true;
}
function isArray(obj) {
  var tmp;
  if (isJsArray(obj)) {
    // Inline function 'kotlin.js.asDynamic' call
    tmp = !obj.$type$;
  } else {
    tmp = false;
  }
  return tmp;
}
function isNumber(a) {
  var tmp;
  if (typeof a === 'number') {
    tmp = true;
  } else {
    tmp = a instanceof Long;
  }
  return tmp;
}
function isComparable(value) {
  var type = typeof value;
  return type === 'string' || type === 'boolean' || isNumber(value) || isInterface(value, Comparable);
}
function isCharSequence(value) {
  return typeof value === 'string' || isInterface(value, CharSequence);
}
function isBooleanArray(a) {
  return isJsArray(a) && a.$type$ === 'BooleanArray';
}
function isByteArray(a) {
  // Inline function 'kotlin.js.jsInstanceOf' call
  return a instanceof Int8Array;
}
function isShortArray(a) {
  // Inline function 'kotlin.js.jsInstanceOf' call
  return a instanceof Int16Array;
}
function isCharArray(a) {
  var tmp;
  // Inline function 'kotlin.js.jsInstanceOf' call
  if (a instanceof Uint16Array) {
    tmp = a.$type$ === 'CharArray';
  } else {
    tmp = false;
  }
  return tmp;
}
function isIntArray(a) {
  // Inline function 'kotlin.js.jsInstanceOf' call
  return a instanceof Int32Array;
}
function isFloatArray(a) {
  // Inline function 'kotlin.js.jsInstanceOf' call
  return a instanceof Float32Array;
}
function isDoubleArray(a) {
  // Inline function 'kotlin.js.jsInstanceOf' call
  return a instanceof Float64Array;
}
var VOID;
function copyOf(_this__u8e3s4, newSize) {
  // Inline function 'kotlin.require' call
  if (!(newSize >= 0)) {
    var message = 'Invalid new array size: ' + newSize + '.';
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  var size = _this__u8e3s4.length;
  var tmp;
  if (newSize < 16 || size < 16) {
    tmp = fillFrom(_this__u8e3s4, new Int32Array(newSize));
  } else if (newSize > size) {
    // Inline function 'kotlin.also' call
    var this_0 = new Int32Array(newSize);
    // Inline function 'kotlin.js.asDynamic' call
    this_0.set(_this__u8e3s4);
    tmp = this_0;
  } else {
    // Inline function 'kotlin.js.asDynamic' call
    tmp = _this__u8e3s4.slice(0, newSize);
  }
  return tmp;
}
function copyOf_0(_this__u8e3s4, newSize) {
  // Inline function 'kotlin.require' call
  if (!(newSize >= 0)) {
    var message = 'Invalid new array size: ' + newSize + '.';
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  return arrayCopyResize(_this__u8e3s4, newSize, null);
}
function contentEquals(_this__u8e3s4, other) {
  return contentEqualsInternal(_this__u8e3s4, other);
}
function asList(_this__u8e3s4) {
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  return new ArrayList(_this__u8e3s4);
}
function sort(_this__u8e3s4) {
  if (_this__u8e3s4.length > 1) {
    sortArray(_this__u8e3s4);
  }
}
function decodeVarLenBase64(base64, fromBase64, resultLength) {
  var result = new Int32Array(resultLength);
  var index = 0;
  var int = 0;
  var shift = 0;
  var inductionVariable = 0;
  var last = base64.length;
  while (inductionVariable < last) {
    var char = charCodeAt(base64, inductionVariable);
    inductionVariable = inductionVariable + 1 | 0;
    // Inline function 'kotlin.code' call
    var sixBit = fromBase64[Char$toInt_impl_972ymf(char)];
    int = int | (sixBit & 31) << shift;
    if (sixBit < 32) {
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      result[_unary__edvuaz] = int;
      int = 0;
      shift = 0;
    } else {
      shift = shift + 5 | 0;
    }
  }
  return result;
}
function isDigitImpl(code) {
  return digitToIntImpl(code) >= 0;
}
function digitToIntImpl(code) {
  var index = binarySearchRange(Digit$getInstance().h2_1, code);
  var diff = code - Digit$getInstance().h2_1[index] | 0;
  return diff < 10 ? diff : -1;
}
function binarySearchRange(array, needle) {
  var bottom = 0;
  var top = array.length - 1 | 0;
  var middle = -1;
  var value = 0;
  while (bottom <= top) {
    middle = (bottom + top | 0) / 2 | 0;
    value = array[middle];
    if (needle > value)
      bottom = middle + 1 | 0;
    else if (needle === value)
      return middle;
    else
      top = middle - 1 | 0;
  }
  return middle - (needle < value ? 1 : 0) | 0;
}
var Digit$instance;
function Digit$getInstance() {
  if (Digit$instance == null)
    new Digit();
  return Digit$instance;
}
function Digit() {
  Digit$instance = this;
  // Inline function 'kotlin.intArrayOf' call
  this.h2_1 = new Int32Array([48, 1632, 1776, 1984, 2406, 2534, 2662, 2790, 2918, 3046, 3174, 3302, 3430, 3558, 3664, 3792, 3872, 4160, 4240, 6112, 6160, 6470, 6608, 6784, 6800, 6992, 7088, 7232, 7248, 42528, 43216, 43264, 43472, 43504, 43600, 44016, 65296, 66720, 68912, 69734, 69872, 69942, 70096, 70384, 70736, 70864, 71248, 71360, 71472, 71904, 72016, 72784, 73040, 73120, 92768, 93008, 120782, 120792, 120802, 120812, 120822, 123200, 123632, 125264, 130032]);
}
function getLetterType(code) {
  var index = binarySearchRange(Letter$getInstance().i2_1, code);
  var rangeStart = Letter$getInstance().i2_1[index];
  var rangeEnd = (rangeStart + Letter$getInstance().j2_1[index] | 0) - 1 | 0;
  var letterCode = Letter$getInstance().k2_1[index];
  if (code > rangeEnd) {
    return 0;
  }
  var lastTwoBits = letterCode & 3;
  if (lastTwoBits === 0) {
    var shift = 2;
    var threshold = rangeStart;
    var inductionVariable = 0;
    if (inductionVariable <= 1)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        threshold = threshold + (letterCode >> shift & 127) | 0;
        if (threshold > code) {
          return 3;
        }
        shift = shift + 7 | 0;
        threshold = threshold + (letterCode >> shift & 127) | 0;
        if (threshold > code) {
          return 0;
        }
        shift = shift + 7 | 0;
      }
       while (inductionVariable <= 1);
    return 3;
  }
  if (letterCode <= 7) {
    return lastTwoBits;
  }
  var distance = code - rangeStart | 0;
  var shift_0 = letterCode <= 31 ? distance % 2 | 0 : distance;
  return letterCode >> imul_0(2, shift_0) & 3;
}
var Letter$instance;
function Letter$getInstance() {
  if (Letter$instance == null)
    new Letter();
  return Letter$instance;
}
function Letter() {
  Letter$instance = this;
  var toBase64 = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/';
  var fromBase64 = new Int32Array(128);
  var inductionVariable = 0;
  var last = charSequenceLength(toBase64) - 1 | 0;
  if (inductionVariable <= last)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      // Inline function 'kotlin.code' call
      var this_0 = charCodeAt(toBase64, i);
      fromBase64[Char$toInt_impl_972ymf(this_0)] = i;
    }
     while (inductionVariable <= last);
  var rangeStartDiff = 'hCgBpCQGYHZH5BRpBPPPPPPRMP5BPPlCPP6BkEPPPPcPXPzBvBrB3BOiDoBHwD+E3DauCnFmBmB2D6E1BlBTiBmBlBP5BhBiBrBvBjBqBnBPRtBiCmCtBlB0BmB5BiB7BmBgEmChBZgCoEoGVpBSfRhBPqKQ2BwBYoFgB4CJuTiEvBuCuDrF5DgEgFlJ1DgFmBQtBsBRGsB+BPiBlD1EIjDPRPPPQPPPPPGQSQS/DxENVNU+B9zCwBwBPPCkDPNnBPqDYY1R8B7FkFgTgwGgwUwmBgKwBuBScmEP/BPPPPPPrBP8B7F1B/ErBqC6B7BiBmBfQsBUwCw/KwqIwLwETPcPjQgJxFgBlBsD7ByBhStFzCgEoBoBgDoBoBgIgKgG3BpB0EsEwEwCpD3EgJgCgCgMnF5FwH3D8B5CkFP2DlBTjGgEgIkG8FgIgFgB/BWsBgFqBxCkNyD5E8C5LwGwmBg8CggFggJgSgIgYgBgFgHghGgoBg4IwKw1CwEw7FaaaISaVPPQLaVPQaSIaaaaaaaaaaaaeaaGaaGaaGaaGaTjqCgOgqBgIiBpB1lBkBQTQQSSgB1qEg4pBgiEgHw0FwqKggC';
  var diff = decodeVarLenBase64(rangeStartDiff, fromBase64, 363);
  var start = new Int32Array(diff.length);
  var inductionVariable_0 = 0;
  var last_0 = diff.length - 1 | 0;
  if (inductionVariable_0 <= last_0)
    do {
      var i_0 = inductionVariable_0;
      inductionVariable_0 = inductionVariable_0 + 1 | 0;
      if (i_0 === 0) {
        start[i_0] = diff[i_0];
      } else {
        start[i_0] = start[i_0 - 1 | 0] + diff[i_0] | 0;
      }
    }
     while (inductionVariable_0 <= last_0);
  this.i2_1 = start;
  var rangeLength = 'aaMBXHYH5BRpBPPPPPPRMP5BPPlCPPzBDOOPPcPXPzBvBjB3BOhDmBBpB7DoDYxB+EiBP1DoExBkBQhBekBPmBgBhBctBiBMWOOXhCsBpBkBUV3Ba4BkB0DlCgBXgBtD4FSdBfPhBPpKP0BvBXjEQ2CGsT8DhBtCqDpFvD1D3E0IrD2EkBJrBDOBsB+BPiBlB1EIjDPPPPPPPPPPPGPPMNLsBNPNPKCvBvBPPCkDPBmBPhDXXgD4B6FzEgDguG9vUtkB9JcuBSckEP/BPPPPPPBPf4FrBjEhBpC3B5BKaWPrBOwCk/KsCuLqDHPbPxPsFtEaaqD6BxB8FgFpCwCoBoBuCkBkBkD3JoB2BfzEmChEmBoDtEpHzBzBkB9E+EwG1DwB4CwCOwCkBQlBiDoCwF1DbsBgBgBVrBwEgBmC9EhC4E7CyBTqfkGvhBnS5RwHwCgBgBgF4gG2mBJ/IsNpEKaaaHSaVPPPLaVPPaPHaaaaaaaaaaaacZZGZZGZZGZZGZTPvCsBlGiBiBBjBPPOORRfR+2pB1hE+Gi0FxpH+Qr6E';
  this.j2_1 = decodeVarLenBase64(rangeLength, fromBase64, 363);
  var rangeCategory = 'GFjgggUHGGFFZZZmzpz5qB6s6020B60ptltB6smt2sB60mz22B1+vv+8BZZ5s2850BW5q1ymtB506smzBF3q1q1qB1q1q1+Bgii4wDTm74g3KiggxqM60q1q1Bq1o1q1BF1qlrqrBZ2q5wprBGFZWWZGHFsjiooLowgmOowjkwCkgoiIk7ligGogiioBkwkiYkzj2oNoi+sbkwj04DghhkQ8wgiYkgoioDsgnkwC4gikQ//v+85BkwvoIsgoyI4yguI0whiwEowri4CoghsJowgqYowgm4DkwgsY/nwnzPowhmYkg6wI8yggZswikwHgxgmIoxgqYkwgk4DkxgmIkgoioBsgssoBgzgyI8g9gL8g9kI0wgwJoxgkoC0wgioFkw/wI0w53iF4gioYowjmgBHGq1qkgwBF1q1q8qBHwghuIwghyKk0goQkwgoQk3goQHGFHkyg0pBgxj6IoinkxDswno7Ikwhz9Bo0gioB8z48Rwli0xN0mpjoX8w78pDwltoqKHFGGwwgsIHFH3q1q16BFHWFZ1q10q1B2qlwq1B1q10q1B2q1yq1B6q1gq1Biq1qhxBir1qp1Bqt1q1qB1g1q1+B//3q16B///q1qBH/qlqq9Bholqq9B1i00a1q10qD1op1HkwmigEigiy6Cptogq1Bixo1kDq7/j00B2qgoBWGFm1lz50B6s5q1+BGWhggzhwBFFhgk4//Bo2jigE8wguI8wguI8wgugUog1qoB4qjmIwwi2KgkYHHH4lBgiFWkgIWoghssMmz5smrBZ3q1y50B5sm7gzBtz1smzB5smz50BqzqtmzB5sgzqzBF2/9//5BowgoIwmnkzPkwgk4C8ys65BkgoqI0wgy6FghquZo2giY0ghiIsgh24B4ghsQ8QF/v1q1OFs0O8iCHHF1qggz/B8wg6Iznv+//B08QgohsjK0QGFk7hsQ4ghm4IozgmJ8hh8wI0zhi7LwygwwB4jhoiBGFHGFglEH4iF4ghiIowhiQ8yk+pQoglsxCgnjkgQwwgmI0zh65IwztszCsymkxbGFHoljkwTkgksxa8imq7SkjtoqHkgkmagmnooFkwxkJ8wgiI8xg04BghhkQ8wgkIkgpigD0mpogFgmqkI810ogJkw92qDHHGFghhiQowgw5DkgvxQkwgigHg1jioF41piwIkxgqqE4j4vI40qioGowggyDHkwnBHHHH8z49xEwwvqpBGFs5iiwQowgigHHHHswoogCs9i6YHGFGFFGF1qilowBi0q0q1B2qkq1qBFGF1qq0qwBq1q0q1BFq0q0qxBGFGFGFGFGFGFGFGFFGFFGFFGFFGF1qxq1sB0llugEHHGFHwwg2JkghiI/nzhg4Bz58nvOz5smvOwwguIwwgiIkyimIHHHHHHHH';
  this.k2_1 = decodeVarLenBase64(rangeCategory, fromBase64, 363);
}
function isWhitespaceImpl(code) {
  return (9 <= code ? code <= 13 : false) || (28 <= code ? code <= 32 : false) || code === 160 || (code > 4096 && (code === 5760 || (8192 <= code ? code <= 8202 : false) || code === 8232 || code === 8233 || code === 8239 || code === 8287 || code === 12288));
}
function Comparator() {
}
function takeHighestOneBit(_this__u8e3s4) {
  var tmp;
  if (_this__u8e3s4 === 0) {
    tmp = 0;
  } else {
    // Inline function 'kotlin.countLeadingZeroBits' call
    tmp = 1 << (31 - clz32(_this__u8e3s4) | 0);
  }
  return tmp;
}
function isNaN_0(_this__u8e3s4) {
  return Number.isNaN(_this__u8e3s4);
}
var Unit$instance;
function Unit() {
}
protoOf(Unit).toString = function () {
  return 'kotlin.Unit';
};
function uintCompare(v1, v2) {
  var tmp;
  if (v1 === v2) {
    tmp = 0;
  } else {
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.uintToDouble' call
    if (v1 >>> 0 < v2 >>> 0) {
      tmp = -1;
    } else {
      tmp = 1;
    }
  }
  return tmp;
}
function copyToArray(collection) {
  var tmp;
  // Inline function 'kotlin.js.asDynamic' call
  if (collection.toArray !== undefined) {
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    tmp = collection.toArray();
  } else {
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp = collectionToArray(collection);
  }
  return tmp;
}
function checkIndexOverflow(index) {
  if (index < 0) {
    throwIndexOverflow();
  }
  return index;
}
function arrayCopy(source, destination, destinationOffset, startIndex, endIndex) {
  AbstractList$Companion$instance.m2(startIndex, endIndex, source.length);
  var rangeSize = endIndex - startIndex | 0;
  AbstractList$Companion$instance.m2(destinationOffset, destinationOffset + rangeSize | 0, destination.length);
  if (isView(destination) && isView(source)) {
    // Inline function 'kotlin.js.asDynamic' call
    var subrange = source.subarray(startIndex, endIndex);
    // Inline function 'kotlin.js.asDynamic' call
    destination.set(subrange, destinationOffset);
  } else {
    if (!(source === destination) || destinationOffset <= startIndex) {
      var inductionVariable = 0;
      if (inductionVariable < rangeSize)
        do {
          var index = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          destination[destinationOffset + index | 0] = source[startIndex + index | 0];
        }
         while (inductionVariable < rangeSize);
    } else {
      var inductionVariable_0 = rangeSize - 1 | 0;
      if (0 <= inductionVariable_0)
        do {
          var index_0 = inductionVariable_0;
          inductionVariable_0 = inductionVariable_0 + -1 | 0;
          destination[destinationOffset + index_0 | 0] = source[startIndex + index_0 | 0];
        }
         while (0 <= inductionVariable_0);
    }
  }
}
function terminateCollectionToArray(collectionSize, array) {
  return array;
}
function collectionToArray(collection) {
  return collectionToArrayCommonImpl(collection);
}
function arrayOfNulls(reference, size) {
  // Inline function 'kotlin.arrayOfNulls' call
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  return Array(size);
}
function setOf(element) {
  return hashSetOf([element]);
}
function listOf(element) {
  // Inline function 'kotlin.arrayOf' call
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  var tmp$ret$0 = [element];
  return new ArrayList(tmp$ret$0);
}
function mapCapacity(expectedSize) {
  return expectedSize;
}
function sort_0(_this__u8e3s4) {
  collectionsSort(_this__u8e3s4, naturalOrder());
}
function collectionsSort(list, comparator) {
  if (list.l() <= 1)
    return Unit$instance;
  var array = copyToArray(list);
  sortArrayWith(array, comparator);
  var inductionVariable = 0;
  var last = array.length;
  if (inductionVariable < last)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      list.n2(i, array[i]);
    }
     while (inductionVariable < last);
}
function AbstractMutableCollection() {
  AbstractCollection.call(this);
}
protoOf(AbstractMutableCollection).r = function (elements) {
  this.o2();
  var modified = false;
  var _iterator__ex2g4s = elements.i();
  while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    if (this.h(element))
      modified = true;
  }
  return modified;
};
protoOf(AbstractMutableCollection).toJSON = function () {
  return this.toArray();
};
protoOf(AbstractMutableCollection).o2 = function () {
};
function AbstractMutableList$IteratorImpl($outer) {
  this.r2_1 = $outer;
  this.p2_1 = 0;
  this.q2_1 = -1;
}
protoOf(AbstractMutableList$IteratorImpl).j = function () {
  return this.p2_1 < this.r2_1.l();
};
protoOf(AbstractMutableList$IteratorImpl).k = function () {
  if (!this.j())
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var _unary__edvuaz = this.p2_1;
  this.p2_1 = _unary__edvuaz + 1 | 0;
  this.q2_1 = _unary__edvuaz;
  return this.r2_1.m(this.q2_1);
};
function AbstractMutableList() {
  AbstractMutableCollection.call(this);
  this.s2_1 = 0;
}
protoOf(AbstractMutableList).h = function (element) {
  this.o2();
  this.t2(this.l(), element);
  return true;
};
protoOf(AbstractMutableList).i = function () {
  return new AbstractMutableList$IteratorImpl(this);
};
protoOf(AbstractMutableList).j1 = function (element) {
  return this.u2(element) >= 0;
};
protoOf(AbstractMutableList).u2 = function (element) {
  var tmp$ret$0;
  $l$block: {
    // Inline function 'kotlin.collections.indexOfFirst' call
    var index = 0;
    var _iterator__ex2g4s = this.i();
    while (_iterator__ex2g4s.j()) {
      var item = _iterator__ex2g4s.k();
      if (equals(item, element)) {
        tmp$ret$0 = index;
        break $l$block;
      }
      index = index + 1 | 0;
    }
    tmp$ret$0 = -1;
  }
  return tmp$ret$0;
};
protoOf(AbstractMutableList).equals = function (other) {
  if (other === this)
    return true;
  if (!(!(other == null) && isInterface(other, KtList)))
    return false;
  return AbstractList$Companion$instance.v2(this, other);
};
protoOf(AbstractMutableList).hashCode = function () {
  return AbstractList$Companion$instance.w2(this);
};
function AbstractMutableMap() {
  AbstractMap.call(this);
  this.z2_1 = null;
  this.a3_1 = null;
}
protoOf(AbstractMutableMap).b3 = function () {
  return new HashMapValuesDefault(this);
};
protoOf(AbstractMutableMap).q1 = function () {
  var tmp0_elvis_lhs = this.a3_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.also' call
    var this_0 = this.b3();
    this.a3_1 = this_0;
    tmp = this_0;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(AbstractMutableMap).o2 = function () {
};
function AbstractMutableSet() {
  AbstractMutableCollection.call(this);
}
protoOf(AbstractMutableSet).equals = function (other) {
  if (other === this)
    return true;
  if (!(!(other == null) && isInterface(other, KtSet)))
    return false;
  return AbstractSet$Companion$instance.g3(this, other);
};
protoOf(AbstractMutableSet).hashCode = function () {
  return AbstractSet$Companion$instance.h3(this);
};
function arrayOfUninitializedElements(capacity) {
  // Inline function 'kotlin.require' call
  if (!(capacity >= 0)) {
    var message = 'capacity must be non-negative.';
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  // Inline function 'kotlin.arrayOfNulls' call
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  return Array(capacity);
}
function resetRange(_this__u8e3s4, fromIndex, toIndex) {
  // Inline function 'kotlin.js.nativeFill' call
  // Inline function 'kotlin.js.asDynamic' call
  _this__u8e3s4.fill(null, fromIndex, toIndex);
}
function copyOfUninitializedElements(_this__u8e3s4, newSize) {
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  return copyOf_0(_this__u8e3s4, newSize);
}
var ArrayList$Companion$instance;
function ArrayList$Companion$getInstance() {
  ArrayList$static_init();
  return ArrayList$Companion$instance;
}
var ArrayList$static_init_state;
function ArrayList$static_init() {
  var state = ArrayList$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(ArrayList);
  }
  ArrayList$static_init_state = 0;
  try {
    if (ArrayList$Companion$instance == null)
      new ArrayList$Companion();
  } catch ($p) {
    var reason = $p;
    ArrayList$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
function ArrayList$Companion() {
  ArrayList$Companion$instance = this;
  // Inline function 'kotlin.also' call
  var this_0 = ArrayList$ArrayList_init_$Create$_0(0);
  this_0.q_1 = true;
  this.i3_1 = this_0;
}
function ArrayList$ArrayList_init_$Init$($this) {
  ArrayList$static_init();
  // Inline function 'kotlin.emptyArray' call
  var tmp$ret$0 = [];
  ArrayList.call($this, tmp$ret$0);
  return $this;
}
function ArrayList$ArrayList_init_$Create$() {
  return ArrayList$ArrayList_init_$Init$(objectCreate(protoOf(ArrayList)));
}
function ArrayList$ArrayList_init_$Init$_0(initialCapacity, $this) {
  ArrayList$static_init();
  // Inline function 'kotlin.emptyArray' call
  var tmp$ret$0 = [];
  ArrayList.call($this, tmp$ret$0);
  // Inline function 'kotlin.require' call
  if (!(initialCapacity >= 0)) {
    var message = 'Negative initial capacity: ' + initialCapacity;
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  return $this;
}
function ArrayList$ArrayList_init_$Create$_0(initialCapacity) {
  return ArrayList$ArrayList_init_$Init$_0(initialCapacity, objectCreate(protoOf(ArrayList)));
}
function ArrayList$ArrayList_init_$Init$_1(elements, $this) {
  ArrayList$static_init();
  // Inline function 'kotlin.collections.toTypedArray' call
  var tmp$ret$0 = copyToArray(elements);
  ArrayList.call($this, tmp$ret$0);
  return $this;
}
function ArrayList$ArrayList_init_$Create$_1(elements) {
  return ArrayList$ArrayList_init_$Init$_1(elements, objectCreate(protoOf(ArrayList)));
}
function ArrayList$increaseLength($this, amount) {
  var previous = $this.l();
  // Inline function 'kotlin.js.asDynamic' call
  $this.p_1.length = $this.l() + amount | 0;
  return previous;
}
function ArrayList$rangeCheck($this, index) {
  // Inline function 'kotlin.apply' call
  AbstractList$Companion$instance.j3(index, $this.l());
  return index;
}
function ArrayList$insertionRangeCheck($this, index) {
  // Inline function 'kotlin.apply' call
  AbstractList$Companion$instance.k3(index, $this.l());
  return index;
}
function ArrayList(array) {
  ArrayList$Companion$getInstance();
  ArrayList$static_init();
  AbstractMutableList.call(this);
  this.p_1 = array;
  this.q_1 = false;
}
protoOf(ArrayList).l = function () {
  return this.p_1.length;
};
protoOf(ArrayList).m = function (index) {
  return this.p_1[ArrayList$rangeCheck(this, index)];
};
protoOf(ArrayList).n2 = function (index, element) {
  this.o2();
  ArrayList$rangeCheck(this, index);
  // Inline function 'kotlin.apply' call
  var this_0 = this.p_1[index];
  this.p_1[index] = element;
  return this_0;
};
protoOf(ArrayList).h = function (element) {
  this.o2();
  // Inline function 'kotlin.js.asDynamic' call
  this.p_1.push(element);
  this.s2_1 = this.s2_1 + 1 | 0;
  return true;
};
protoOf(ArrayList).t2 = function (index, element) {
  this.o2();
  // Inline function 'kotlin.js.asDynamic' call
  this.p_1.splice(ArrayList$insertionRangeCheck(this, index), 0, element);
  this.s2_1 = this.s2_1 + 1 | 0;
};
protoOf(ArrayList).r = function (elements) {
  this.o2();
  if (elements.n())
    return false;
  var offset = ArrayList$increaseLength(this, elements.l());
  // Inline function 'kotlin.collections.forEachIndexed' call
  var index = 0;
  var _iterator__ex2g4s = elements.i();
  while (_iterator__ex2g4s.j()) {
    var item = _iterator__ex2g4s.k();
    var _unary__edvuaz = index;
    index = _unary__edvuaz + 1 | 0;
    var index_0 = checkIndexOverflow(_unary__edvuaz);
    this.p_1[offset + index_0 | 0] = item;
  }
  this.s2_1 = this.s2_1 + 1 | 0;
  return true;
};
protoOf(ArrayList).u2 = function (element) {
  return indexOf(this.p_1, element);
};
protoOf(ArrayList).toString = function () {
  return arrayToString(this.p_1);
};
protoOf(ArrayList).l3 = function () {
  return [].slice.call(this.p_1);
};
protoOf(ArrayList).toArray = function () {
  return this.l3();
};
protoOf(ArrayList).o2 = function () {
  if (this.q_1)
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
};
var _stableSortingIsSupported;
function sortArrayWith(array, comparator) {
  if (getStableSortingIsSupported()) {
    var comparison = sortArrayWith$lambda(comparator);
    // Inline function 'kotlin.js.asDynamic' call
    array.sort(comparison);
  } else {
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    mergeSort(array, 0, get_lastIndex(array), comparator);
  }
}
function sortArray(array) {
  if (getStableSortingIsSupported()) {
    var comparison = sortArray$lambda;
    // Inline function 'kotlin.js.asDynamic' call
    array.sort(comparison);
  } else {
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    mergeSort(array, 0, get_lastIndex(array), naturalOrder());
  }
}
function getStableSortingIsSupported() {
  var tmp0_safe_receiver = _stableSortingIsSupported;
  if (tmp0_safe_receiver == null)
    null;
  else {
    // Inline function 'kotlin.let' call
    return tmp0_safe_receiver;
  }
  _stableSortingIsSupported = false;
  // Inline function 'kotlin.js.unsafeCast' call
  var array = [];
  var inductionVariable = 0;
  if (inductionVariable < 600)
    do {
      var index = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      // Inline function 'kotlin.js.asDynamic' call
      array.push(index);
    }
     while (inductionVariable < 600);
  var comparison = getStableSortingIsSupported$lambda;
  // Inline function 'kotlin.js.asDynamic' call
  array.sort(comparison);
  var inductionVariable_0 = 1;
  var last = array.length;
  if (inductionVariable_0 < last)
    do {
      var index_0 = inductionVariable_0;
      inductionVariable_0 = inductionVariable_0 + 1 | 0;
      var a = array[index_0 - 1 | 0];
      var b = array[index_0];
      if ((a & 3) === (b & 3) && a >= b)
        return false;
    }
     while (inductionVariable_0 < last);
  _stableSortingIsSupported = true;
  return true;
}
function mergeSort(array, start, endInclusive, comparator) {
  // Inline function 'kotlin.arrayOfNulls' call
  var size = array.length;
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  var buffer = Array(size);
  var result = mergeSort_0(array, buffer, start, endInclusive, comparator);
  if (!(result === array)) {
    var inductionVariable = start;
    if (inductionVariable <= endInclusive)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        array[i] = result[i];
      }
       while (!(i === endInclusive));
  }
}
function mergeSort_0(array, buffer, start, end, comparator) {
  if (start === end) {
    return array;
  }
  var median = (start + end | 0) / 2 | 0;
  var left = mergeSort_0(array, buffer, start, median, comparator);
  var right = mergeSort_0(array, buffer, median + 1 | 0, end, comparator);
  var target = left === buffer ? array : buffer;
  var leftIndex = start;
  var rightIndex = median + 1 | 0;
  var inductionVariable = start;
  if (inductionVariable <= end)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      if (leftIndex <= median && rightIndex <= end) {
        var leftValue = left[leftIndex];
        var rightValue = right[rightIndex];
        if (comparator.compare(leftValue, rightValue) <= 0) {
          target[i] = leftValue;
          leftIndex = leftIndex + 1 | 0;
        } else {
          target[i] = rightValue;
          rightIndex = rightIndex + 1 | 0;
        }
      } else if (leftIndex <= median) {
        target[i] = left[leftIndex];
        leftIndex = leftIndex + 1 | 0;
      } else {
        target[i] = right[rightIndex];
        rightIndex = rightIndex + 1 | 0;
      }
    }
     while (!(i === end));
  return target;
}
function sortArrayWith$lambda($comparator) {
  return function (a, b) {
    return $comparator.compare(a, b);
  };
}
function sortArray$lambda(a, b) {
  return compareTo(a, b);
}
function getStableSortingIsSupported$lambda(a, b) {
  return (a & 3) - (b & 3) | 0;
}
function HashMap$HashMap_init_$Init$(internalMap, $this) {
  AbstractMutableMap.call($this);
  HashMap.call($this);
  $this.q3_1 = internalMap;
  return $this;
}
function HashMap$HashMap_init_$Init$_0($this) {
  HashMap$HashMap_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$(), $this);
  return $this;
}
function HashMap$HashMap_init_$Create$() {
  return HashMap$HashMap_init_$Init$_0(objectCreate(protoOf(HashMap)));
}
function HashMap$HashMap_init_$Init$_1(initialCapacity, loadFactor, $this) {
  HashMap$HashMap_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$_1(initialCapacity, loadFactor), $this);
  return $this;
}
function HashMap$HashMap_init_$Init$_2(initialCapacity, $this) {
  HashMap$HashMap_init_$Init$_1(initialCapacity, 1.0, $this);
  return $this;
}
protoOf(HashMap).n1 = function (key) {
  return this.q3_1.s3(key);
};
protoOf(HashMap).o1 = function (value) {
  return this.q3_1.o1(value);
};
protoOf(HashMap).b3 = function () {
  return new HashMapValues(this.q3_1);
};
protoOf(HashMap).r1 = function () {
  var tmp0_elvis_lhs = this.r3_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.also' call
    var this_0 = new HashMapEntrySet(this.q3_1);
    this.r3_1 = this_0;
    tmp = this_0;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(HashMap).p1 = function (key) {
  return this.q3_1.p1(key);
};
protoOf(HashMap).c3 = function (key, value) {
  return this.q3_1.c3(key, value);
};
protoOf(HashMap).l = function () {
  return this.q3_1.l();
};
function HashMap() {
  this.r3_1 = null;
}
function HashMapValues(backing) {
  AbstractMutableCollection.call(this);
  this.t3_1 = backing;
}
protoOf(HashMapValues).l = function () {
  return this.t3_1.l();
};
protoOf(HashMapValues).n = function () {
  return this.t3_1.l() === 0;
};
protoOf(HashMapValues).u3 = function (element) {
  return this.t3_1.o1(element);
};
protoOf(HashMapValues).j1 = function (element) {
  if (!true)
    return false;
  return this.u3(element);
};
protoOf(HashMapValues).v3 = function (element) {
  throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
};
protoOf(HashMapValues).h = function (element) {
  return this.v3(element);
};
protoOf(HashMapValues).w3 = function (elements) {
  throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
};
protoOf(HashMapValues).r = function (elements) {
  return this.w3(elements);
};
protoOf(HashMapValues).i = function () {
  return this.t3_1.x3();
};
protoOf(HashMapValues).o2 = function () {
  return this.t3_1.y3();
};
function HashMapEntrySet(backing) {
  HashMapEntrySetBase.call(this, backing);
}
protoOf(HashMapEntrySet).i = function () {
  return this.a4_1.b4();
};
function HashMapEntrySetBase(backing) {
  AbstractMutableSet.call(this);
  this.a4_1 = backing;
}
protoOf(HashMapEntrySetBase).l = function () {
  return this.a4_1.l();
};
protoOf(HashMapEntrySetBase).n = function () {
  return this.a4_1.l() === 0;
};
protoOf(HashMapEntrySetBase).c4 = function (element) {
  return this.a4_1.e4(element);
};
protoOf(HashMapEntrySetBase).j1 = function (element) {
  if (!(!(element == null) && isInterface(element, Map$Entry)))
    return false;
  var tmp = ensureNotNull(element);
  return this.c4(isInterface(tmp, Map$Entry) ? tmp : THROW_CCE());
};
protoOf(HashMapEntrySetBase).d4 = function (element) {
  throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
};
protoOf(HashMapEntrySetBase).h = function (element) {
  var tmp = ensureNotNull(element);
  return this.d4(isInterface(tmp, Map$Entry) ? tmp : THROW_CCE());
};
protoOf(HashMapEntrySetBase).r = function (elements) {
  throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
};
protoOf(HashMapEntrySetBase).k1 = function (elements) {
  return this.a4_1.f4(elements);
};
protoOf(HashMapEntrySetBase).o2 = function () {
  return this.a4_1.y3();
};
function HashMapValuesDefault$iterator$1($entryIterator) {
  this.g4_1 = $entryIterator;
}
protoOf(HashMapValuesDefault$iterator$1).j = function () {
  return this.g4_1.j();
};
protoOf(HashMapValuesDefault$iterator$1).k = function () {
  return this.g4_1.k().m1();
};
function HashMapValuesDefault(backingMap) {
  AbstractMutableCollection.call(this);
  this.h4_1 = backingMap;
}
protoOf(HashMapValuesDefault).v3 = function (element) {
  throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0('Add is not supported on values');
};
protoOf(HashMapValuesDefault).h = function (element) {
  return this.v3(element);
};
protoOf(HashMapValuesDefault).u3 = function (element) {
  return this.h4_1.o1(element);
};
protoOf(HashMapValuesDefault).j1 = function (element) {
  if (!true)
    return false;
  return this.u3(element);
};
protoOf(HashMapValuesDefault).i = function () {
  var entryIterator = this.h4_1.r1().i();
  return new HashMapValuesDefault$iterator$1(entryIterator);
};
protoOf(HashMapValuesDefault).l = function () {
  return this.h4_1.l();
};
protoOf(HashMapValuesDefault).o2 = function () {
  return this.h4_1.o2();
};
function HashSet$HashSet_init_$Init$(map, $this) {
  AbstractMutableSet.call($this);
  HashSet.call($this);
  $this.i4_1 = map;
  return $this;
}
function HashSet$HashSet_init_$Init$_0($this) {
  HashSet$HashSet_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$(), $this);
  return $this;
}
function HashSet$HashSet_init_$Create$() {
  return HashSet$HashSet_init_$Init$_0(objectCreate(protoOf(HashSet)));
}
function HashSet$HashSet_init_$Init$_1(elements, $this) {
  HashSet$HashSet_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$_0(elements.l()), $this);
  var _iterator__ex2g4s = elements.i();
  while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    $this.i4_1.c3(element, true);
  }
  return $this;
}
function HashSet$HashSet_init_$Init$_2(initialCapacity, loadFactor, $this) {
  HashSet$HashSet_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$_1(initialCapacity, loadFactor), $this);
  return $this;
}
function HashSet$HashSet_init_$Init$_3(initialCapacity, $this) {
  HashSet$HashSet_init_$Init$_2(initialCapacity, 1.0, $this);
  return $this;
}
function HashSet$HashSet_init_$Create$_0(initialCapacity) {
  return HashSet$HashSet_init_$Init$_3(initialCapacity, objectCreate(protoOf(HashSet)));
}
protoOf(HashSet).h = function (element) {
  return this.i4_1.c3(element, true) == null;
};
protoOf(HashSet).j1 = function (element) {
  return this.i4_1.s3(element);
};
protoOf(HashSet).n = function () {
  return this.i4_1.l() === 0;
};
protoOf(HashSet).i = function () {
  return this.i4_1.j4();
};
protoOf(HashSet).l = function () {
  return this.i4_1.l();
};
function HashSet() {
}
var InternalHashMap$Companion$instance;
function InternalHashMap$Companion$computeHashSize($this, capacity) {
  return takeHighestOneBit(imul_0(coerceAtLeast(capacity, 1), 3));
}
function InternalHashMap$Companion$computeShift($this, hashSize) {
  // Inline function 'kotlin.countLeadingZeroBits' call
  return clz32(hashSize) + 1 | 0;
}
function InternalHashMap$EntryRef$checkForComodification($this) {
  if (!($this.u4_1.r4_1 === $this.w4_1))
    throw ConcurrentModificationException$ConcurrentModificationException_init_$Create$_0('The backing map has been modified after this entry was obtained.');
}
function InternalHashMap$InternalHashMap_init_$Init$($this) {
  InternalHashMap$InternalHashMap_init_$Init$_0(8, $this);
  return $this;
}
function InternalHashMap$InternalHashMap_init_$Create$() {
  return InternalHashMap$InternalHashMap_init_$Init$(objectCreate(protoOf(InternalHashMap)));
}
function InternalHashMap$InternalHashMap_init_$Init$_0(initialCapacity, $this) {
  InternalHashMap.call($this, arrayOfUninitializedElements(initialCapacity), null, new Int32Array(initialCapacity), new Int32Array(InternalHashMap$Companion$computeHashSize(InternalHashMap$Companion$instance, initialCapacity)), 2, 0);
  return $this;
}
function InternalHashMap$InternalHashMap_init_$Create$_0(initialCapacity) {
  return InternalHashMap$InternalHashMap_init_$Init$_0(initialCapacity, objectCreate(protoOf(InternalHashMap)));
}
function InternalHashMap$InternalHashMap_init_$Init$_1(initialCapacity, loadFactor, $this) {
  InternalHashMap$InternalHashMap_init_$Init$_0(initialCapacity, $this);
  // Inline function 'kotlin.require' call
  if (!(loadFactor > 0)) {
    var message = 'Non-positive load factor: ' + loadFactor;
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  return $this;
}
function InternalHashMap$InternalHashMap_init_$Create$_1(initialCapacity, loadFactor) {
  return InternalHashMap$InternalHashMap_init_$Init$_1(initialCapacity, loadFactor, objectCreate(protoOf(InternalHashMap)));
}
function InternalHashMap$_get_capacity__buo70k($this) {
  return $this.k4_1.length;
}
function InternalHashMap$_get_hashSize__jh291t($this) {
  return $this.n4_1.length;
}
function InternalHashMap$registerModification($this) {
  $this.r4_1 = $this.r4_1 + 1 | 0;
}
function InternalHashMap$ensureExtraCapacity($this, n) {
  if (InternalHashMap$shouldCompact($this, n)) {
    InternalHashMap$compact($this, true);
  } else {
    InternalHashMap$ensureCapacity($this, $this.p4_1 + n | 0);
  }
}
function InternalHashMap$shouldCompact($this, extraCapacity) {
  var spareCapacity = InternalHashMap$_get_capacity__buo70k($this) - $this.p4_1 | 0;
  var gaps = $this.p4_1 - $this.l() | 0;
  return spareCapacity < extraCapacity && (gaps + spareCapacity | 0) >= extraCapacity && gaps >= (InternalHashMap$_get_capacity__buo70k($this) / 4 | 0);
}
function InternalHashMap$ensureCapacity($this, minCapacity) {
  if (minCapacity < 0)
    throw RuntimeException$RuntimeException_init_$Create$_0('too many elements');
  if (minCapacity > InternalHashMap$_get_capacity__buo70k($this)) {
    var newSize = AbstractList$Companion$instance.x4(InternalHashMap$_get_capacity__buo70k($this), minCapacity);
    $this.k4_1 = copyOfUninitializedElements($this.k4_1, newSize);
    var tmp0_safe_receiver = $this.l4_1;
    $this.l4_1 = tmp0_safe_receiver == null ? null : copyOfUninitializedElements(tmp0_safe_receiver, newSize);
    $this.m4_1 = copyOf($this.m4_1, newSize);
    var newHashSize = InternalHashMap$Companion$computeHashSize(InternalHashMap$Companion$instance, newSize);
    if (newHashSize > InternalHashMap$_get_hashSize__jh291t($this)) {
      InternalHashMap$rehash($this, newHashSize);
    }
  }
}
function InternalHashMap$allocateValuesArray($this) {
  var curValuesArray = $this.l4_1;
  if (!(curValuesArray == null))
    return curValuesArray;
  var newValuesArray = arrayOfUninitializedElements(InternalHashMap$_get_capacity__buo70k($this));
  $this.l4_1 = newValuesArray;
  return newValuesArray;
}
function InternalHashMap$hash($this, key) {
  return key == null ? 0 : imul_0(hashCode_0(key), -1640531527) >>> $this.q4_1 | 0;
}
function InternalHashMap$compact($this, updateHashArray) {
  var i = 0;
  var j = 0;
  var valuesArray = $this.l4_1;
  while (i < $this.p4_1) {
    var hash = $this.m4_1[i];
    if (hash >= 0) {
      $this.k4_1[j] = $this.k4_1[i];
      if (!(valuesArray == null)) {
        valuesArray[j] = valuesArray[i];
      }
      if (updateHashArray) {
        $this.m4_1[j] = hash;
        $this.n4_1[hash] = j + 1 | 0;
      }
      j = j + 1 | 0;
    }
    i = i + 1 | 0;
  }
  resetRange($this.k4_1, j, $this.p4_1);
  if (valuesArray == null)
    null;
  else {
    resetRange(valuesArray, j, $this.p4_1);
  }
  $this.p4_1 = j;
}
function InternalHashMap$rehash($this, newHashSize) {
  InternalHashMap$registerModification($this);
  if ($this.p4_1 > $this.s4_1) {
    InternalHashMap$compact($this, false);
  }
  $this.n4_1 = new Int32Array(newHashSize);
  $this.q4_1 = InternalHashMap$Companion$computeShift(InternalHashMap$Companion$instance, newHashSize);
  var i = 0;
  while (i < $this.p4_1) {
    var _unary__edvuaz = i;
    i = _unary__edvuaz + 1 | 0;
    if (!InternalHashMap$putRehash($this, _unary__edvuaz)) {
      throw IllegalStateException$IllegalStateException_init_$Create$_0('This cannot happen with fixed magic multiplier and grow-only hash array. Have object hashCodes changed?');
    }
  }
}
function InternalHashMap$putRehash($this, i) {
  var hash = InternalHashMap$hash($this, $this.k4_1[i]);
  var probesLeft = $this.o4_1;
  while (true) {
    var index = $this.n4_1[hash];
    if (index === 0) {
      $this.n4_1[hash] = i + 1 | 0;
      $this.m4_1[i] = hash;
      return true;
    }
    probesLeft = probesLeft - 1 | 0;
    if (probesLeft < 0)
      return false;
    var _unary__edvuaz = hash;
    hash = _unary__edvuaz - 1 | 0;
    if (_unary__edvuaz === 0)
      hash = InternalHashMap$_get_hashSize__jh291t($this) - 1 | 0;
  }
}
function InternalHashMap$findKey($this, key) {
  var hash = InternalHashMap$hash($this, key);
  var probesLeft = $this.o4_1;
  while (true) {
    var index = $this.n4_1[hash];
    if (index === 0)
      return -1;
    if (equals($this.k4_1[index - 1 | 0], key))
      return index - 1 | 0;
    probesLeft = probesLeft - 1 | 0;
    if (probesLeft < 0)
      return -1;
    var _unary__edvuaz = hash;
    hash = _unary__edvuaz - 1 | 0;
    if (_unary__edvuaz === 0)
      hash = InternalHashMap$_get_hashSize__jh291t($this) - 1 | 0;
  }
}
function InternalHashMap$findValue($this, value) {
  var i = $this.p4_1;
  $l$loop: while (true) {
    i = i - 1 | 0;
    if (!(i >= 0)) {
      break $l$loop;
    }
    if ($this.m4_1[i] >= 0 && equals(ensureNotNull($this.l4_1)[i], value))
      return i;
  }
  return -1;
}
function InternalHashMap$addKey($this, key) {
  $this.y3();
  retry: while (true) {
    var hash = InternalHashMap$hash($this, key);
    var tentativeMaxProbeDistance = coerceAtMost(imul_0($this.o4_1, 2), InternalHashMap$_get_hashSize__jh291t($this) / 2 | 0);
    var probeDistance = 0;
    while (true) {
      var index = $this.n4_1[hash];
      if (index === 0) {
        if ($this.p4_1 >= InternalHashMap$_get_capacity__buo70k($this)) {
          InternalHashMap$ensureExtraCapacity($this, 1);
          continue retry;
        }
        var _unary__edvuaz = $this.p4_1;
        $this.p4_1 = _unary__edvuaz + 1 | 0;
        var putIndex = _unary__edvuaz;
        $this.k4_1[putIndex] = key;
        $this.m4_1[putIndex] = hash;
        $this.n4_1[hash] = putIndex + 1 | 0;
        $this.s4_1 = $this.s4_1 + 1 | 0;
        InternalHashMap$registerModification($this);
        if (probeDistance > $this.o4_1)
          $this.o4_1 = probeDistance;
        return putIndex;
      }
      if (equals($this.k4_1[index - 1 | 0], key)) {
        return -index | 0;
      }
      probeDistance = probeDistance + 1 | 0;
      if (probeDistance > tentativeMaxProbeDistance) {
        InternalHashMap$rehash($this, imul_0(InternalHashMap$_get_hashSize__jh291t($this), 2));
        continue retry;
      }
      var _unary__edvuaz_0 = hash;
      hash = _unary__edvuaz_0 - 1 | 0;
      if (_unary__edvuaz_0 === 0)
        hash = InternalHashMap$_get_hashSize__jh291t($this) - 1 | 0;
    }
  }
}
function InternalHashMap$contentEquals($this, other) {
  return $this.s4_1 === other.l() && $this.f4(other.r1());
}
function InternalHashMap$Companion() {
  this.y4_1 = -1640531527;
  this.z4_1 = 8;
  this.a5_1 = 2;
  this.b5_1 = -1;
}
function InternalHashMap$Itr(map) {
  this.c5_1 = map;
  this.d5_1 = 0;
  this.e5_1 = -1;
  this.f5_1 = this.c5_1.r4_1;
  this.g5();
}
protoOf(InternalHashMap$Itr).g5 = function () {
  while (this.d5_1 < this.c5_1.p4_1 && this.c5_1.m4_1[this.d5_1] < 0) {
    this.d5_1 = this.d5_1 + 1 | 0;
  }
};
protoOf(InternalHashMap$Itr).j = function () {
  return this.d5_1 < this.c5_1.p4_1;
};
protoOf(InternalHashMap$Itr).h5 = function () {
  if (!(this.c5_1.r4_1 === this.f5_1))
    throw ConcurrentModificationException$ConcurrentModificationException_init_$Create$();
};
function InternalHashMap$KeysItr(map) {
  InternalHashMap$Itr.call(this, map);
}
protoOf(InternalHashMap$KeysItr).k = function () {
  this.h5();
  if (this.d5_1 >= this.c5_1.p4_1)
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var _unary__edvuaz = this.d5_1;
  this.d5_1 = _unary__edvuaz + 1 | 0;
  this.e5_1 = _unary__edvuaz;
  var result = this.c5_1.k4_1[this.e5_1];
  this.g5();
  return result;
};
function InternalHashMap$ValuesItr(map) {
  InternalHashMap$Itr.call(this, map);
}
protoOf(InternalHashMap$ValuesItr).k = function () {
  this.h5();
  if (this.d5_1 >= this.c5_1.p4_1)
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var _unary__edvuaz = this.d5_1;
  this.d5_1 = _unary__edvuaz + 1 | 0;
  this.e5_1 = _unary__edvuaz;
  var result = ensureNotNull(this.c5_1.l4_1)[this.e5_1];
  this.g5();
  return result;
};
function InternalHashMap$EntriesItr(map) {
  InternalHashMap$Itr.call(this, map);
}
protoOf(InternalHashMap$EntriesItr).k = function () {
  this.h5();
  if (this.d5_1 >= this.c5_1.p4_1)
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var _unary__edvuaz = this.d5_1;
  this.d5_1 = _unary__edvuaz + 1 | 0;
  this.e5_1 = _unary__edvuaz;
  var result = new InternalHashMap$EntryRef(this.c5_1, this.e5_1);
  this.g5();
  return result;
};
protoOf(InternalHashMap$EntriesItr).u5 = function () {
  if (this.d5_1 >= this.c5_1.p4_1)
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var _unary__edvuaz = this.d5_1;
  this.d5_1 = _unary__edvuaz + 1 | 0;
  this.e5_1 = _unary__edvuaz;
  // Inline function 'kotlin.hashCode' call
  var tmp0_safe_receiver = this.c5_1.k4_1[this.e5_1];
  var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : hashCode_0(tmp0_safe_receiver);
  var tmp = tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs;
  // Inline function 'kotlin.hashCode' call
  var tmp0_safe_receiver_0 = ensureNotNull(this.c5_1.l4_1)[this.e5_1];
  var tmp1_elvis_lhs_0 = tmp0_safe_receiver_0 == null ? null : hashCode_0(tmp0_safe_receiver_0);
  var result = tmp ^ (tmp1_elvis_lhs_0 == null ? 0 : tmp1_elvis_lhs_0);
  this.g5();
  return result;
};
protoOf(InternalHashMap$EntriesItr).v5 = function (sb) {
  if (this.d5_1 >= this.c5_1.p4_1)
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var _unary__edvuaz = this.d5_1;
  this.d5_1 = _unary__edvuaz + 1 | 0;
  this.e5_1 = _unary__edvuaz;
  var key = this.c5_1.k4_1[this.e5_1];
  if (equals(key, this.c5_1))
    sb.y5('(this Map)');
  else
    sb.x5(key);
  sb.z5(Char$__init__impl__fq95zl(61));
  var value = ensureNotNull(this.c5_1.l4_1)[this.e5_1];
  if (equals(value, this.c5_1))
    sb.y5('(this Map)');
  else
    sb.x5(value);
  this.g5();
};
function InternalHashMap$EntryRef(map, index) {
  this.u4_1 = map;
  this.v4_1 = index;
  this.w4_1 = this.u4_1.r4_1;
}
protoOf(InternalHashMap$EntryRef).l1 = function () {
  InternalHashMap$EntryRef$checkForComodification(this);
  return this.u4_1.k4_1[this.v4_1];
};
protoOf(InternalHashMap$EntryRef).m1 = function () {
  InternalHashMap$EntryRef$checkForComodification(this);
  return ensureNotNull(this.u4_1.l4_1)[this.v4_1];
};
protoOf(InternalHashMap$EntryRef).equals = function (other) {
  var tmp;
  var tmp_0;
  if (!(other == null) && isInterface(other, Map$Entry)) {
    tmp_0 = equals(other.l1(), this.l1());
  } else {
    tmp_0 = false;
  }
  if (tmp_0) {
    tmp = equals(other.m1(), this.m1());
  } else {
    tmp = false;
  }
  return tmp;
};
protoOf(InternalHashMap$EntryRef).hashCode = function () {
  // Inline function 'kotlin.hashCode' call
  var tmp0_safe_receiver = this.l1();
  var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : hashCode_0(tmp0_safe_receiver);
  var tmp = tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs;
  // Inline function 'kotlin.hashCode' call
  var tmp0_safe_receiver_0 = this.m1();
  var tmp1_elvis_lhs_0 = tmp0_safe_receiver_0 == null ? null : hashCode_0(tmp0_safe_receiver_0);
  return tmp ^ (tmp1_elvis_lhs_0 == null ? 0 : tmp1_elvis_lhs_0);
};
protoOf(InternalHashMap$EntryRef).toString = function () {
  return toString_0(this.l1()) + '=' + toString_0(this.m1());
};
function InternalHashMap(keysArray, valuesArray, presenceArray, hashArray, maxProbeDistance, length) {
  this.k4_1 = keysArray;
  this.l4_1 = valuesArray;
  this.m4_1 = presenceArray;
  this.n4_1 = hashArray;
  this.o4_1 = maxProbeDistance;
  this.p4_1 = length;
  this.q4_1 = InternalHashMap$Companion$computeShift(InternalHashMap$Companion$instance, InternalHashMap$_get_hashSize__jh291t(this));
  this.r4_1 = 0;
  this.s4_1 = 0;
  this.t4_1 = false;
}
protoOf(InternalHashMap).l = function () {
  return this.s4_1;
};
protoOf(InternalHashMap).a6 = function () {
  this.y3();
  this.t4_1 = true;
};
protoOf(InternalHashMap).o1 = function (value) {
  return InternalHashMap$findValue(this, value) >= 0;
};
protoOf(InternalHashMap).p1 = function (key) {
  var index = InternalHashMap$findKey(this, key);
  if (index < 0)
    return null;
  return ensureNotNull(this.l4_1)[index];
};
protoOf(InternalHashMap).s3 = function (key) {
  return InternalHashMap$findKey(this, key) >= 0;
};
protoOf(InternalHashMap).c3 = function (key, value) {
  var index = InternalHashMap$addKey(this, key);
  var valuesArray = InternalHashMap$allocateValuesArray(this);
  if (index < 0) {
    var oldValue = valuesArray[(-index | 0) - 1 | 0];
    valuesArray[(-index | 0) - 1 | 0] = value;
    return oldValue;
  } else {
    valuesArray[index] = value;
    return null;
  }
};
protoOf(InternalHashMap).equals = function (other) {
  var tmp;
  if (other === this) {
    tmp = true;
  } else {
    var tmp_0;
    if (!(other == null) && isInterface(other, KtMap)) {
      tmp_0 = InternalHashMap$contentEquals(this, other);
    } else {
      tmp_0 = false;
    }
    tmp = tmp_0;
  }
  return tmp;
};
protoOf(InternalHashMap).hashCode = function () {
  var result = 0;
  var it = this.b4();
  while (it.j()) {
    result = result + it.u5() | 0;
  }
  return result;
};
protoOf(InternalHashMap).toString = function () {
  var sb = StringBuilder$StringBuilder_init_$Create$(2 + imul_0(this.s4_1, 3) | 0);
  sb.y5('{');
  var i = 0;
  var it = this.b4();
  while (it.j()) {
    if (i > 0) {
      sb.y5(', ');
    }
    it.v5(sb);
    i = i + 1 | 0;
  }
  sb.y5('}');
  return sb.toString();
};
protoOf(InternalHashMap).y3 = function () {
  if (this.t4_1)
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
};
protoOf(InternalHashMap).e4 = function (entry) {
  var index = InternalHashMap$findKey(this, entry.l1());
  if (index < 0)
    return false;
  return equals(ensureNotNull(this.l4_1)[index], entry.m1());
};
protoOf(InternalHashMap).b6 = function (entry) {
  return this.e4(isInterface(entry, Map$Entry) ? entry : THROW_CCE());
};
protoOf(InternalHashMap).j4 = function () {
  return new InternalHashMap$KeysItr(this);
};
protoOf(InternalHashMap).x3 = function () {
  return new InternalHashMap$ValuesItr(this);
};
protoOf(InternalHashMap).b4 = function () {
  return new InternalHashMap$EntriesItr(this);
};
function InternalMap() {
}
var LinkedHashMap$EmptyHolder$instance;
function LinkedHashMap$EmptyHolder$getInstance() {
  if (LinkedHashMap$EmptyHolder$instance == null)
    new LinkedHashMap$EmptyHolder();
  return LinkedHashMap$EmptyHolder$instance;
}
function LinkedHashMap$LinkedHashMap_init_$Init$($this) {
  HashMap$HashMap_init_$Init$_0($this);
  LinkedHashMap.call($this);
  return $this;
}
function LinkedHashMap$LinkedHashMap_init_$Create$() {
  return LinkedHashMap$LinkedHashMap_init_$Init$(objectCreate(protoOf(LinkedHashMap)));
}
function LinkedHashMap$LinkedHashMap_init_$Init$_0(initialCapacity, $this) {
  HashMap$HashMap_init_$Init$_2(initialCapacity, $this);
  LinkedHashMap.call($this);
  return $this;
}
function LinkedHashMap$LinkedHashMap_init_$Create$_0(initialCapacity) {
  return LinkedHashMap$LinkedHashMap_init_$Init$_0(initialCapacity, objectCreate(protoOf(LinkedHashMap)));
}
function LinkedHashMap$LinkedHashMap_init_$Init$_1(internalMap, $this) {
  HashMap$HashMap_init_$Init$(internalMap, $this);
  LinkedHashMap.call($this);
  return $this;
}
function LinkedHashMap$LinkedHashMap_init_$Create$_1(internalMap) {
  return LinkedHashMap$LinkedHashMap_init_$Init$_1(internalMap, objectCreate(protoOf(LinkedHashMap)));
}
function LinkedHashMap$EmptyHolder() {
  LinkedHashMap$EmptyHolder$instance = this;
  // Inline function 'kotlin.also' call
  var this_0 = InternalHashMap$InternalHashMap_init_$Create$_0(0);
  this_0.a6();
  this.c6_1 = LinkedHashMap$LinkedHashMap_init_$Create$_1(this_0);
}
protoOf(LinkedHashMap).j6 = function () {
  this.q3_1.a6();
  var tmp;
  if (this.l() > 0) {
    tmp = this;
  } else {
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp = LinkedHashMap$EmptyHolder$getInstance().c6_1;
  }
  return tmp;
};
protoOf(LinkedHashMap).o2 = function () {
  return this.q3_1.y3();
};
function LinkedHashMap() {
}
function LinkedHashSet$LinkedHashSet_init_$Init$($this) {
  HashSet$HashSet_init_$Init$_0($this);
  LinkedHashSet.call($this);
  return $this;
}
function LinkedHashSet$LinkedHashSet_init_$Create$() {
  return LinkedHashSet$LinkedHashSet_init_$Init$(objectCreate(protoOf(LinkedHashSet)));
}
function LinkedHashSet$LinkedHashSet_init_$Init$_0(elements, $this) {
  HashSet$HashSet_init_$Init$_1(elements, $this);
  LinkedHashSet.call($this);
  return $this;
}
function LinkedHashSet$LinkedHashSet_init_$Create$_0(elements) {
  return LinkedHashSet$LinkedHashSet_init_$Init$_0(elements, objectCreate(protoOf(LinkedHashSet)));
}
function LinkedHashSet$LinkedHashSet_init_$Init$_1(initialCapacity, loadFactor, $this) {
  HashSet$HashSet_init_$Init$_2(initialCapacity, loadFactor, $this);
  LinkedHashSet.call($this);
  return $this;
}
function LinkedHashSet$LinkedHashSet_init_$Init$_2(initialCapacity, $this) {
  LinkedHashSet$LinkedHashSet_init_$Init$_1(initialCapacity, 1.0, $this);
  return $this;
}
function LinkedHashSet$LinkedHashSet_init_$Create$_1(initialCapacity) {
  return LinkedHashSet$LinkedHashSet_init_$Init$_2(initialCapacity, objectCreate(protoOf(LinkedHashSet)));
}
protoOf(LinkedHashSet).o2 = function () {
  return this.i4_1.y3();
};
function LinkedHashSet() {
}
function NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Init$($this) {
  RuntimeException$RuntimeException_init_$Init$($this);
  NoWhenBranchMatchedException.call($this);
  return $this;
}
function NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$() {
  var tmp = NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Init$(objectCreate(protoOf(NoWhenBranchMatchedException)));
  captureStack(tmp, NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$);
  return tmp;
}
function NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Init$_0(message, $this) {
  RuntimeException$RuntimeException_init_$Init$_0(message, $this);
  NoWhenBranchMatchedException.call($this);
  return $this;
}
function NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$_0(message) {
  var tmp = NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Init$_0(message, objectCreate(protoOf(NoWhenBranchMatchedException)));
  captureStack(tmp, NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$_0);
  return tmp;
}
function NoWhenBranchMatchedException() {
  captureStack(this, NoWhenBranchMatchedException);
}
function throwNoWhenBranchMatchedException(subject) {
  var tmp0_elvis_lhs = getKClassFromExpression(subject).l6();
  throw NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$_0('No branch matched for subject: ' + toString_1(tmp0_elvis_lhs == null ? subject : tmp0_elvis_lhs));
}
function fillFrom(src, dst) {
  var srcLen = src.length;
  var dstLen = dst.length;
  var index = 0;
  // Inline function 'kotlin.js.unsafeCast' call
  var arr = dst;
  while (index < srcLen && index < dstLen) {
    var tmp = index;
    var _unary__edvuaz = index;
    index = _unary__edvuaz + 1 | 0;
    arr[tmp] = src[_unary__edvuaz];
  }
  return dst;
}
function arrayCopyResize(source, newSize, defaultValue) {
  // Inline function 'kotlin.js.unsafeCast' call
  var result = source.slice(0, newSize);
  // Inline function 'kotlin.copyArrayType' call
  if (source.$type$ !== undefined) {
    result.$type$ = source.$type$;
  }
  var index = source.length;
  if (newSize > index) {
    // Inline function 'kotlin.js.asDynamic' call
    result.length = newSize;
    while (index < newSize) {
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      result[_unary__edvuaz] = defaultValue;
    }
  }
  return result;
}
function lazy(initializer) {
  return new UnsafeLazyImpl(initializer);
}
function KClass() {
}
function KClassImpl() {
}
protoOf(KClassImpl).equals = function (other) {
  var tmp;
  if (other instanceof NothingKClassImpl) {
    tmp = false;
  } else {
    if (other instanceof KClassImpl) {
      tmp = (equals(this.m6(), other.m6()) && this.l6() == other.l6());
    } else {
      tmp = false;
    }
  }
  return tmp;
};
protoOf(KClassImpl).hashCode = function () {
  var tmp0_safe_receiver = this.l6();
  var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : getStringHashCode(tmp0_safe_receiver);
  return tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs;
};
protoOf(KClassImpl).toString = function () {
  return 'class ' + this.l6();
};
var NothingKClassImpl$instance;
function NothingKClassImpl$getInstance() {
  if (NothingKClassImpl$instance == null)
    new NothingKClassImpl();
  return NothingKClassImpl$instance;
}
function NothingKClassImpl() {
  NothingKClassImpl$instance = this;
  KClassImpl.call(this);
  this.n6_1 = 'Nothing';
}
protoOf(NothingKClassImpl).l6 = function () {
  return this.n6_1;
};
protoOf(NothingKClassImpl).m6 = function () {
  throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0("There's no native JS class for Nothing type");
};
protoOf(NothingKClassImpl).equals = function (other) {
  return other === this;
};
protoOf(NothingKClassImpl).hashCode = function () {
  return 0;
};
function PrimitiveKClassImpl(jClass, simpleName, isInstanceFunction) {
  KClassImpl.call(this);
  this.o6_1 = jClass;
  this.p6_1 = simpleName;
  this.q6_1 = isInstanceFunction;
}
protoOf(PrimitiveKClassImpl).m6 = function () {
  return this.o6_1;
};
protoOf(PrimitiveKClassImpl).l6 = function () {
  return this.p6_1;
};
function SimpleKClassImpl(jClass) {
  KClassImpl.call(this);
  this.r6_1 = jClass;
  // Inline function 'kotlin.js.asDynamic' call
  var tmp0_safe_receiver = this.r6_1.$metadata$;
  // Inline function 'kotlin.js.unsafeCast' call
  this.s6_1 = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.simpleName;
}
protoOf(SimpleKClassImpl).m6 = function () {
  return this.r6_1;
};
protoOf(SimpleKClassImpl).l6 = function () {
  return this.s6_1;
};
function KProperty1() {
}
function get_functionClasses() {
  _init_properties_primitives_kt__3fums4();
  return functionClasses;
}
var functionClasses;
var PrimitiveClasses$instance;
function PrimitiveClasses$getInstance() {
  if (PrimitiveClasses$instance == null)
    new PrimitiveClasses();
  return PrimitiveClasses$instance;
}
function PrimitiveClasses$PrimitiveClasses$anyClass$lambda(it) {
  return !(it == null);
}
function PrimitiveClasses$PrimitiveClasses$numberClass$lambda(it) {
  return isNumber(it);
}
function PrimitiveClasses$PrimitiveClasses$booleanClass$lambda(it) {
  return !(it == null) && typeof it === 'boolean';
}
function PrimitiveClasses$PrimitiveClasses$byteClass$lambda(it) {
  return !(it == null) && typeof it === 'number';
}
function PrimitiveClasses$PrimitiveClasses$shortClass$lambda(it) {
  return !(it == null) && typeof it === 'number';
}
function PrimitiveClasses$PrimitiveClasses$intClass$lambda(it) {
  return !(it == null) && typeof it === 'number';
}
function PrimitiveClasses$PrimitiveClasses$longClass$lambda(it) {
  return it instanceof Long;
}
function PrimitiveClasses$PrimitiveClasses$floatClass$lambda(it) {
  return !(it == null) && typeof it === 'number';
}
function PrimitiveClasses$PrimitiveClasses$doubleClass$lambda(it) {
  return !(it == null) && typeof it === 'number';
}
function PrimitiveClasses$PrimitiveClasses$arrayClass$lambda(it) {
  return !(it == null) && isArray(it);
}
function PrimitiveClasses$PrimitiveClasses$stringClass$lambda(it) {
  return !(it == null) && typeof it === 'string';
}
function PrimitiveClasses$PrimitiveClasses$throwableClass$lambda(it) {
  return it instanceof Error;
}
function PrimitiveClasses$PrimitiveClasses$booleanArrayClass$lambda(it) {
  return !(it == null) && isBooleanArray(it);
}
function PrimitiveClasses$PrimitiveClasses$charArrayClass$lambda(it) {
  return !(it == null) && isCharArray(it);
}
function PrimitiveClasses$PrimitiveClasses$byteArrayClass$lambda(it) {
  return !(it == null) && isByteArray(it);
}
function PrimitiveClasses$PrimitiveClasses$shortArrayClass$lambda(it) {
  return !(it == null) && isShortArray(it);
}
function PrimitiveClasses$PrimitiveClasses$intArrayClass$lambda(it) {
  return !(it == null) && isIntArray(it);
}
function PrimitiveClasses$PrimitiveClasses$bigintClass$lambda(it) {
  return typeof it === 'bigint';
}
function PrimitiveClasses$PrimitiveClasses$longArrayClass$lambda(it) {
  return !(it == null) && isLongArray(it);
}
function PrimitiveClasses$PrimitiveClasses$floatArrayClass$lambda(it) {
  return !(it == null) && isFloatArray(it);
}
function PrimitiveClasses$PrimitiveClasses$doubleArrayClass$lambda(it) {
  return !(it == null) && isDoubleArray(it);
}
function PrimitiveClasses$PrimitiveClasses$functionClass$lambda($arity) {
  return function (it) {
    var tmp;
    if (typeof it === 'function') {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = it.length === $arity;
    } else {
      tmp = false;
    }
    return tmp;
  };
}
function PrimitiveClasses() {
  PrimitiveClasses$instance = this;
  var tmp = Object;
  this.anyClass = new PrimitiveKClassImpl(tmp, 'Any', PrimitiveClasses$PrimitiveClasses$anyClass$lambda);
  var tmp_0 = Number;
  this.numberClass = new PrimitiveKClassImpl(tmp_0, 'Number', PrimitiveClasses$PrimitiveClasses$numberClass$lambda);
  this.nothingClass = NothingKClassImpl$getInstance();
  var tmp_1 = Boolean;
  this.booleanClass = new PrimitiveKClassImpl(tmp_1, 'Boolean', PrimitiveClasses$PrimitiveClasses$booleanClass$lambda);
  var tmp_2 = Number;
  this.byteClass = new PrimitiveKClassImpl(tmp_2, 'Byte', PrimitiveClasses$PrimitiveClasses$byteClass$lambda);
  var tmp_3 = Number;
  this.shortClass = new PrimitiveKClassImpl(tmp_3, 'Short', PrimitiveClasses$PrimitiveClasses$shortClass$lambda);
  var tmp_4 = Number;
  this.intClass = new PrimitiveKClassImpl(tmp_4, 'Int', PrimitiveClasses$PrimitiveClasses$intClass$lambda);
  var tmp_5 = Long;
  this.longClass = new PrimitiveKClassImpl(tmp_5, 'Long', PrimitiveClasses$PrimitiveClasses$longClass$lambda);
  var tmp_6 = Number;
  this.floatClass = new PrimitiveKClassImpl(tmp_6, 'Float', PrimitiveClasses$PrimitiveClasses$floatClass$lambda);
  var tmp_7 = Number;
  this.doubleClass = new PrimitiveKClassImpl(tmp_7, 'Double', PrimitiveClasses$PrimitiveClasses$doubleClass$lambda);
  var tmp_8 = Array;
  this.arrayClass = new PrimitiveKClassImpl(tmp_8, 'Array', PrimitiveClasses$PrimitiveClasses$arrayClass$lambda);
  var tmp_9 = String;
  this.stringClass = new PrimitiveKClassImpl(tmp_9, 'String', PrimitiveClasses$PrimitiveClasses$stringClass$lambda);
  var tmp_10 = Error;
  this.throwableClass = new PrimitiveKClassImpl(tmp_10, 'Throwable', PrimitiveClasses$PrimitiveClasses$throwableClass$lambda);
  var tmp_11 = Array;
  this.booleanArrayClass = new PrimitiveKClassImpl(tmp_11, 'BooleanArray', PrimitiveClasses$PrimitiveClasses$booleanArrayClass$lambda);
  var tmp_12 = Uint16Array;
  this.charArrayClass = new PrimitiveKClassImpl(tmp_12, 'CharArray', PrimitiveClasses$PrimitiveClasses$charArrayClass$lambda);
  var tmp_13 = Int8Array;
  this.byteArrayClass = new PrimitiveKClassImpl(tmp_13, 'ByteArray', PrimitiveClasses$PrimitiveClasses$byteArrayClass$lambda);
  var tmp_14 = Int16Array;
  this.shortArrayClass = new PrimitiveKClassImpl(tmp_14, 'ShortArray', PrimitiveClasses$PrimitiveClasses$shortArrayClass$lambda);
  var tmp_15 = Int32Array;
  this.intArrayClass = new PrimitiveKClassImpl(tmp_15, 'IntArray', PrimitiveClasses$PrimitiveClasses$intArrayClass$lambda);
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  var tmp_16 = typeof BigInt === 'undefined' ? VOID : BigInt;
  this.bigIntClass = new PrimitiveKClassImpl(tmp_16, 'BigInt', PrimitiveClasses$PrimitiveClasses$bigintClass$lambda);
  var tmp_17 = Array;
  this.longArrayClass = new PrimitiveKClassImpl(tmp_17, 'LongArray', PrimitiveClasses$PrimitiveClasses$longArrayClass$lambda);
  var tmp_18 = Float32Array;
  this.floatArrayClass = new PrimitiveKClassImpl(tmp_18, 'FloatArray', PrimitiveClasses$PrimitiveClasses$floatArrayClass$lambda);
  var tmp_19 = Float64Array;
  this.doubleArrayClass = new PrimitiveKClassImpl(tmp_19, 'DoubleArray', PrimitiveClasses$PrimitiveClasses$doubleArrayClass$lambda);
}
protoOf(PrimitiveClasses).t6 = function () {
  return this.anyClass;
};
protoOf(PrimitiveClasses).u6 = function () {
  return this.numberClass;
};
protoOf(PrimitiveClasses).v6 = function () {
  return this.nothingClass;
};
protoOf(PrimitiveClasses).w6 = function () {
  return this.booleanClass;
};
protoOf(PrimitiveClasses).x6 = function () {
  return this.byteClass;
};
protoOf(PrimitiveClasses).y6 = function () {
  return this.shortClass;
};
protoOf(PrimitiveClasses).z6 = function () {
  return this.intClass;
};
protoOf(PrimitiveClasses).a7 = function () {
  return this.longClass;
};
protoOf(PrimitiveClasses).b7 = function () {
  return this.floatClass;
};
protoOf(PrimitiveClasses).c7 = function () {
  return this.doubleClass;
};
protoOf(PrimitiveClasses).d7 = function () {
  return this.arrayClass;
};
protoOf(PrimitiveClasses).e7 = function () {
  return this.stringClass;
};
protoOf(PrimitiveClasses).f7 = function () {
  return this.throwableClass;
};
protoOf(PrimitiveClasses).g7 = function () {
  return this.booleanArrayClass;
};
protoOf(PrimitiveClasses).h7 = function () {
  return this.charArrayClass;
};
protoOf(PrimitiveClasses).i7 = function () {
  return this.byteArrayClass;
};
protoOf(PrimitiveClasses).j7 = function () {
  return this.shortArrayClass;
};
protoOf(PrimitiveClasses).k7 = function () {
  return this.intArrayClass;
};
protoOf(PrimitiveClasses).l7 = function () {
  return this.bigIntClass;
};
protoOf(PrimitiveClasses).m7 = function () {
  return this.longArrayClass;
};
protoOf(PrimitiveClasses).n7 = function () {
  return this.floatArrayClass;
};
protoOf(PrimitiveClasses).o7 = function () {
  return this.doubleArrayClass;
};
protoOf(PrimitiveClasses).functionClass = function (arity) {
  var tmp0_elvis_lhs = get_functionClasses()[arity];
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.run' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var tmp_0 = Function;
    var tmp_1 = 'Function' + arity;
    var result = new PrimitiveKClassImpl(tmp_0, tmp_1, PrimitiveClasses$PrimitiveClasses$functionClass$lambda(arity));
    // Inline function 'kotlin.js.asDynamic' call
    get_functionClasses()[arity] = result;
    tmp = result;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
var properties_initialized_primitives_kt_jle18u;
function _init_properties_primitives_kt__3fums4() {
  var state = properties_initialized_primitives_kt_jle18u;
  if (!state)
    return Unit$instance;
  if (state === 2)
    staticInitializationFailureWithClassName();
  properties_initialized_primitives_kt_jle18u = 0;
  try {
    // Inline function 'kotlin.arrayOfNulls' call
    functionClasses = Array(0);
  } catch ($p) {
    var reason = $p;
    properties_initialized_primitives_kt_jle18u = 2;
    staticInitializationFailure(reason);
  }
}
function getKClass(jClass) {
  if (jClass === String) {
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return PrimitiveClasses$getInstance().stringClass;
  }
  // Inline function 'kotlin.js.asDynamic' call
  var metadata = jClass.$metadata$;
  var tmp;
  if (metadata != null) {
    var tmp_0;
    if (metadata.$kClass$ == null) {
      var kClass = new SimpleKClassImpl(jClass);
      metadata.$kClass$ = kClass;
      tmp_0 = kClass;
    } else {
      tmp_0 = metadata.$kClass$;
    }
    tmp = tmp_0;
  } else {
    tmp = new SimpleKClassImpl(jClass);
  }
  return tmp;
}
function getKClassFromExpression(e) {
  switch (typeof e) {
    case 'string':
      var tmp = PrimitiveClasses$getInstance().stringClass;
      break;
    case 'number':
      var tmp_0;
      // Inline function 'kotlin.js.jsBitwiseOr' call

      // Inline function 'kotlin.js.asDynamic' call

      if ((e | 0) === e) {
        tmp_0 = PrimitiveClasses$getInstance().intClass;
      } else {
        tmp_0 = PrimitiveClasses$getInstance().doubleClass;
      }

      tmp = tmp_0;
      break;
    case 'bigint':
      tmp = false && BigInt.asIntN(64, e) === e ? PrimitiveClasses$getInstance().longClass : PrimitiveClasses$getInstance().bigIntClass;
      break;
    case 'boolean':
      tmp = PrimitiveClasses$getInstance().booleanClass;
      break;
    case 'function':
      // Inline function 'kotlin.js.asDynamic' call

      tmp = PrimitiveClasses$getInstance().functionClass(e.length);
      break;
    default:
      var tmp_1;
      if (isBooleanArray(e)) {
        tmp_1 = PrimitiveClasses$getInstance().booleanArrayClass;
      } else {
        if (isCharArray(e)) {
          tmp_1 = PrimitiveClasses$getInstance().charArrayClass;
        } else {
          if (isByteArray(e)) {
            tmp_1 = PrimitiveClasses$getInstance().byteArrayClass;
          } else {
            if (isShortArray(e)) {
              tmp_1 = PrimitiveClasses$getInstance().shortArrayClass;
            } else {
              if (isIntArray(e)) {
                tmp_1 = PrimitiveClasses$getInstance().intArrayClass;
              } else {
                if (isLongArray(e)) {
                  tmp_1 = PrimitiveClasses$getInstance().m7();
                } else {
                  if (isFloatArray(e)) {
                    tmp_1 = PrimitiveClasses$getInstance().floatArrayClass;
                  } else {
                    if (isDoubleArray(e)) {
                      tmp_1 = PrimitiveClasses$getInstance().doubleArrayClass;
                    } else {
                      if (isInterface(e, KClass)) {
                        tmp_1 = getKClass(KClass);
                      } else {
                        if (isArray(e)) {
                          tmp_1 = PrimitiveClasses$getInstance().arrayClass;
                        } else {
                          var constructor = Object.getPrototypeOf(e).constructor;
                          var tmp_2;
                          if (constructor === Object) {
                            tmp_2 = PrimitiveClasses$getInstance().anyClass;
                          } else if (constructor === Error) {
                            tmp_2 = PrimitiveClasses$getInstance().throwableClass;
                          } else {
                            var jsClass = constructor;
                            tmp_2 = getKClass(jsClass);
                          }
                          tmp_1 = tmp_2;
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      tmp = tmp_1;
      break;
  }
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  return tmp;
}
function reset(_this__u8e3s4) {
  _this__u8e3s4.lastIndex = 0;
}
function StringBuilder$StringBuilder_init_$Init$(capacity, $this) {
  StringBuilder$StringBuilder_init_$Init$_0($this);
  return $this;
}
function StringBuilder$StringBuilder_init_$Create$(capacity) {
  return StringBuilder$StringBuilder_init_$Init$(capacity, objectCreate(protoOf(StringBuilder)));
}
function StringBuilder$StringBuilder_init_$Init$_0($this) {
  StringBuilder.call($this, '');
  return $this;
}
function StringBuilder$StringBuilder_init_$Create$_0() {
  return StringBuilder$StringBuilder_init_$Init$_0(objectCreate(protoOf(StringBuilder)));
}
function StringBuilder(content) {
  this.w5_1 = content;
}
protoOf(StringBuilder).a = function () {
  // Inline function 'kotlin.js.asDynamic' call
  return this.w5_1.length;
};
protoOf(StringBuilder).b = function (index) {
  // Inline function 'kotlin.text.getOrElse' call
  var this_0 = this.w5_1;
  var tmp;
  if (0 <= index ? index <= (charSequenceLength(this_0) - 1 | 0) : false) {
    tmp = charSequenceGet(this_0, index);
  } else {
    throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('index: ' + index + ', length: ' + this.a() + '}');
  }
  return tmp;
};
protoOf(StringBuilder).c = function (startIndex, endIndex) {
  return substring_0(this.w5_1, startIndex, endIndex);
};
protoOf(StringBuilder).z5 = function (value) {
  this.w5_1 = this.w5_1 + toString(value);
  return this;
};
protoOf(StringBuilder).g = function (value) {
  this.w5_1 = this.w5_1 + toString_0(value);
  return this;
};
protoOf(StringBuilder).p7 = function (value, startIndex, endIndex) {
  return this.q7(value == null ? 'null' : value, startIndex, endIndex);
};
protoOf(StringBuilder).x5 = function (value) {
  this.w5_1 = this.w5_1 + toString_0(value);
  return this;
};
protoOf(StringBuilder).y5 = function (value) {
  this.w5_1 = this.w5_1 + (value == null ? 'null' : value);
  return this;
};
protoOf(StringBuilder).toString = function () {
  return this.w5_1;
};
protoOf(StringBuilder).q7 = function (value, startIndex, endIndex) {
  var stringCsq = toString_1(value);
  AbstractList$Companion$instance.r7(startIndex, endIndex, stringCsq.length);
  this.w5_1 = this.w5_1 + substring_0(stringCsq, startIndex, endIndex);
  return this;
};
function uppercaseChar(_this__u8e3s4) {
  // Inline function 'kotlin.text.uppercase' call
  // Inline function 'kotlin.js.asDynamic' call
  // Inline function 'kotlin.js.unsafeCast' call
  var uppercase = toString(_this__u8e3s4).toUpperCase();
  return uppercase.length > 1 ? _this__u8e3s4 : charCodeAt(uppercase, 0);
}
function checkRadix(radix) {
  if (!(2 <= radix ? radix <= 36 : false)) {
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('radix ' + radix + ' was not in valid range 2..36');
  }
  return radix;
}
function digitOf(char, radix) {
  var tmp;
  if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(48)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(57)) <= 0) {
    tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(48));
  } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(90)) <= 0) {
    tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(65)) + 10 | 0;
  } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(97)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(122)) <= 0) {
    tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(97)) + 10 | 0;
  } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(128)) < 0) {
    tmp = -1;
  } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65313)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65338)) <= 0) {
    tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(65313)) + 10 | 0;
  } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65345)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65370)) <= 0) {
    tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(65345)) + 10 | 0;
  } else {
    // Inline function 'kotlin.code' call
    var tmp$ret$0 = Char$toInt_impl_972ymf(char);
    tmp = digitToIntImpl(tmp$ret$0);
  }
  // Inline function 'kotlin.let' call
  var it = tmp;
  return it >= radix ? -1 : it;
}
function toInt(_this__u8e3s4) {
  var tmp0_elvis_lhs = toIntOrNull(_this__u8e3s4);
  var tmp;
  if (tmp0_elvis_lhs == null) {
    numberFormatError(_this__u8e3s4);
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
}
var Regex$Companion$instance;
function Regex$Companion$getInstance() {
  Regex$static_init();
  return Regex$Companion$instance;
}
var Regex$static_init_state;
function Regex$static_init() {
  var state = Regex$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(Regex);
  }
  Regex$static_init_state = 0;
  try {
    if (Regex$Companion$instance == null)
      new Regex$Companion();
  } catch ($p) {
    var reason = $p;
    Regex$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
function Regex$Regex_init_$Init$(pattern, $this) {
  Regex$static_init();
  Regex.call($this, pattern, emptySet());
  return $this;
}
function Regex$Regex_init_$Create$(pattern) {
  return Regex$Regex_init_$Init$(pattern, objectCreate(protoOf(Regex)));
}
function Regex$initMatchesEntirePattern($this) {
  var tmp0_elvis_lhs = $this.w7_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.run' call
    var tmp_0;
    if (startsWith_0($this.s7_1, Char$__init__impl__fq95zl(94)) && endsWith($this.s7_1, Char$__init__impl__fq95zl(36))) {
      tmp_0 = $this.u7_1;
    } else {
      return new RegExp('^' + trimEnd(trimStart($this.s7_1, charArrayOf([Char$__init__impl__fq95zl(94)])), charArrayOf([Char$__init__impl__fq95zl(36)])) + '$', toFlags($this.t7_1, 'gu'));
    }
    // Inline function 'kotlin.also' call
    var this_0 = tmp_0;
    $this.w7_1 = this_0;
    tmp = this_0;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
}
function Regex$Companion() {
  Regex$Companion$instance = this;
  this.x7_1 = new RegExp('[\\\\^$*+?.()|[\\]{}]', 'g');
  this.y7_1 = new RegExp('[\\\\$]', 'g');
  this.z7_1 = new RegExp('\\$', 'g');
}
function Regex$Regex$findAll$lambda(this$0, $input, $startIndex) {
  return function () {
    return this$0.a8($input, $startIndex);
  };
}
function Regex$Regex$findAll$lambda_0(match) {
  return match.k();
}
function Regex$Regex$replace$lambda($replacement) {
  return function (it) {
    return substituteGroupRefs(it, $replacement);
  };
}
function Regex(pattern, options) {
  Regex$Companion$getInstance();
  Regex$static_init();
  this.s7_1 = pattern;
  this.t7_1 = toSet(options);
  this.u7_1 = new RegExp(pattern, toFlags(options, 'gu'));
  this.v7_1 = null;
  this.w7_1 = null;
}
protoOf(Regex).b8 = function (input) {
  reset(this.u7_1);
  var match = this.u7_1.exec(toString_1(input));
  return !(match == null) && match.index === 0 && this.u7_1.lastIndex === charSequenceLength(input);
};
protoOf(Regex).a8 = function (input, startIndex) {
  if (startIndex < 0 || startIndex > charSequenceLength(input)) {
    throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('Start index out of bounds: ' + startIndex + ', input length: ' + charSequenceLength(input));
  }
  return findNext(this.u7_1, toString_1(input), startIndex, this.u7_1);
};
protoOf(Regex).c8 = function (input, startIndex, $super) {
  startIndex = startIndex === VOID ? 0 : startIndex;
  return $super === VOID ? this.a8(input, startIndex) : $super.a8.call(this, input, startIndex);
};
protoOf(Regex).d8 = function (input, startIndex) {
  if (startIndex < 0 || startIndex > charSequenceLength(input)) {
    throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('Start index out of bounds: ' + startIndex + ', input length: ' + charSequenceLength(input));
  }
  var tmp = Regex$Regex$findAll$lambda(this, input, startIndex);
  return generateSequence(tmp, Regex$Regex$findAll$lambda_0);
};
protoOf(Regex).e8 = function (input, startIndex, $super) {
  startIndex = startIndex === VOID ? 0 : startIndex;
  return $super === VOID ? this.d8(input, startIndex) : $super.d8.call(this, input, startIndex);
};
protoOf(Regex).f8 = function (input) {
  return findNext(Regex$initMatchesEntirePattern(this), toString_1(input), 0, this.u7_1);
};
protoOf(Regex).g8 = function (input, replacement) {
  if (!contains_1(replacement, Char$__init__impl__fq95zl(92)) && !contains_1(replacement, Char$__init__impl__fq95zl(36))) {
    var tmp0 = toString_1(input);
    // Inline function 'kotlin.text.nativeReplace' call
    var pattern = this.u7_1;
    // Inline function 'kotlin.js.asDynamic' call
    return tmp0.replace(pattern, replacement);
  }
  return this.h8(input, Regex$Regex$replace$lambda(replacement));
};
protoOf(Regex).h8 = function (input, transform) {
  var match = this.c8(input);
  if (match == null)
    return toString_1(input);
  var lastStart = 0;
  var length = charSequenceLength(input);
  var sb = StringBuilder$StringBuilder_init_$Create$(length);
  do {
    var foundMatch = ensureNotNull(match);
    sb.p7(input, lastStart, foundMatch.i8().m8());
    sb.g(transform(foundMatch));
    lastStart = foundMatch.i8().n8() + 1 | 0;
    match = foundMatch.k();
  }
   while (lastStart < length && !(match == null));
  if (lastStart < length) {
    sb.p7(input, lastStart, length);
  }
  return sb.toString();
};
protoOf(Regex).o8 = function (input, limit) {
  requireNonNegativeLimit(limit);
  // Inline function 'kotlin.let' call
  var it = this.e8(input);
  var matches = limit === 0 ? it : take_0(it, limit - 1 | 0);
  // Inline function 'kotlin.collections.mutableListOf' call
  var result = ArrayList$ArrayList_init_$Create$();
  var lastStart = 0;
  var _iterator__ex2g4s = matches.i();
  while (_iterator__ex2g4s.j()) {
    var match = _iterator__ex2g4s.k();
    result.h(toString_1(charSequenceSubSequence(input, lastStart, match.i8().m8())));
    lastStart = match.i8().n8() + 1 | 0;
  }
  result.h(toString_1(charSequenceSubSequence(input, lastStart, charSequenceLength(input))));
  return result;
};
protoOf(Regex).toString = function () {
  return this.u7_1.toString();
};
function toFlags(_this__u8e3s4, prepend) {
  return joinToString_0(_this__u8e3s4, '', prepend, VOID, VOID, VOID, toFlags$lambda);
}
function findNext(_this__u8e3s4, input, from, nextPattern) {
  _this__u8e3s4.lastIndex = from;
  var match = _this__u8e3s4.exec(input);
  if (match == null)
    return null;
  var range = numberRangeToNumber(match.index, _this__u8e3s4.lastIndex - 1 | 0);
  return new findNext$1(range, match, nextPattern, input);
}
function substituteGroupRefs(match, replacement) {
  var index = 0;
  var result = StringBuilder$StringBuilder_init_$Create$_0();
  while (index < replacement.length) {
    var _unary__edvuaz = index;
    index = _unary__edvuaz + 1 | 0;
    var char = charCodeAt(replacement, _unary__edvuaz);
    if (char === Char$__init__impl__fq95zl(92)) {
      if (index === replacement.length)
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('The Char to be escaped is missing');
      var _unary__edvuaz_0 = index;
      index = _unary__edvuaz_0 + 1 | 0;
      result.z5(charCodeAt(replacement, _unary__edvuaz_0));
    } else if (char === Char$__init__impl__fq95zl(36)) {
      if (index === replacement.length)
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Capturing group index is missing');
      if (charCodeAt(replacement, index) === Char$__init__impl__fq95zl(123)) {
        index = index + 1 | 0;
        var endIndex = readGroupName(replacement, index);
        if (index === endIndex)
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Named capturing group reference should have a non-empty name');
        if (endIndex === replacement.length || !(charCodeAt(replacement, endIndex) === Char$__init__impl__fq95zl(125)))
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0("Named capturing group reference is missing trailing '}'");
        var groupName = substring_0(replacement, index, endIndex);
        var tmp0_safe_receiver = get(match.p8(), groupName);
        var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.q8_1;
        result.y5(tmp1_elvis_lhs == null ? '' : tmp1_elvis_lhs);
        index = endIndex + 1 | 0;
      } else {
        var containsArg = charCodeAt(replacement, index);
        if (!(Char$__init__impl__fq95zl(48) <= containsArg ? containsArg <= Char$__init__impl__fq95zl(57) : false))
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Invalid capturing group reference');
        var groups = match.p8();
        var endIndex_0 = readGroupIndex(replacement, index, groups.l());
        var groupIndex = toInt(substring_0(replacement, index, endIndex_0));
        if (groupIndex >= groups.l())
          throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('Group with index ' + groupIndex + ' does not exist');
        var tmp2_safe_receiver = groups.m(groupIndex);
        var tmp3_elvis_lhs = tmp2_safe_receiver == null ? null : tmp2_safe_receiver.q8_1;
        result.y5(tmp3_elvis_lhs == null ? '' : tmp3_elvis_lhs);
        index = endIndex_0;
      }
    } else {
      result.z5(char);
    }
  }
  return result.toString();
}
function MatchGroup(value) {
  this.q8_1 = value;
}
protoOf(MatchGroup).toString = function () {
  return 'MatchGroup(' + 'value=' + this.q8_1 + ')';
};
protoOf(MatchGroup).hashCode = function () {
  return getStringHashCode(this.q8_1);
};
protoOf(MatchGroup).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof MatchGroup))
    return false;
  if (!(this.q8_1 === other.q8_1))
    return false;
  return true;
};
function readGroupName(_this__u8e3s4, startIndex) {
  var index = startIndex;
  while (index < _this__u8e3s4.length && !(charCodeAt(_this__u8e3s4, index) === Char$__init__impl__fq95zl(125))) {
    index = index + 1 | 0;
  }
  return index;
}
function get(_this__u8e3s4, name) {
  var tmp0_elvis_lhs = isInterface(_this__u8e3s4, MatchNamedGroupCollection) ? _this__u8e3s4 : null;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0('Retrieving groups by name is not supported on this platform.');
  } else {
    tmp = tmp0_elvis_lhs;
  }
  var namedGroups = tmp;
  return namedGroups.r8(name);
}
function readGroupIndex(_this__u8e3s4, startIndex, groupCount) {
  var index = startIndex + 1 | 0;
  var groupIndex = Char$minus_impl_uffpsb(charCodeAt(_this__u8e3s4, startIndex), Char$__init__impl__fq95zl(48));
  $l$loop_0: while (true) {
    var tmp;
    if (index < _this__u8e3s4.length) {
      var containsArg = charCodeAt(_this__u8e3s4, index);
      tmp = Char$__init__impl__fq95zl(48) <= containsArg ? containsArg <= Char$__init__impl__fq95zl(57) : false;
    } else {
      tmp = false;
    }
    if (!tmp) {
      break $l$loop_0;
    }
    var newGroupIndex = imul_0(groupIndex, 10) + Char$minus_impl_uffpsb(charCodeAt(_this__u8e3s4, index), Char$__init__impl__fq95zl(48)) | 0;
    if (0 <= newGroupIndex ? newGroupIndex < groupCount : false) {
      groupIndex = newGroupIndex;
      index = index + 1 | 0;
    } else {
      break $l$loop_0;
    }
  }
  return index;
}
function toFlags$lambda(it) {
  return it.u8_1;
}
function _no_name_provided_$findNext$o$groups$o$iterator$lambda_q51ilm(this$0) {
  return function (it) {
    return this$0.m(it);
  };
}
var _no_name_provided_$static_init_state_6m2dco;
function _no_name_provided_$static_init_9bznye() {
  var state = _no_name_provided_$static_init_state_6m2dco;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(findNext$1$groupValues$1);
  }
  _no_name_provided_$static_init_state_6m2dco = 0;
}
function _no_name_provided_$hasOwnPrototypeProperty_q39zv4($this, o, name) {
  // Inline function 'kotlin.js.unsafeCast' call
  return Object.prototype.hasOwnProperty.call(o, name);
}
function _no_name_provided_$advanceToNextCharacter_i4nswc($this, index) {
  if (index < get_lastIndex_1($this.d9_1)) {
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    var code1 = $this.d9_1.charCodeAt(index);
    if (55296 <= code1 ? code1 <= 56319 : false) {
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.unsafeCast' call
      var code2 = $this.d9_1.charCodeAt(index + 1 | 0);
      if (56320 <= code2 ? code2 <= 57343 : false) {
        return index + 2 | 0;
      }
    }
  }
  return index + 1 | 0;
}
function findNext$1$groups$1($match, this$0) {
  this.v8_1 = $match;
  this.w8_1 = this$0;
  AbstractCollection.call(this);
}
protoOf(findNext$1$groups$1).l = function () {
  return this.v8_1.length;
};
protoOf(findNext$1$groups$1).i = function () {
  var tmp = asSequence(get_indices(this));
  return map(tmp, _no_name_provided_$findNext$o$groups$o$iterator$lambda_q51ilm(this)).i();
};
protoOf(findNext$1$groups$1).m = function (index) {
  // Inline function 'kotlin.js.get' call
  // Inline function 'kotlin.js.asDynamic' call
  var tmp0_safe_receiver = this.v8_1[index];
  var tmp;
  if (tmp0_safe_receiver == null) {
    tmp = null;
  } else {
    // Inline function 'kotlin.let' call
    tmp = new MatchGroup(tmp0_safe_receiver);
  }
  return tmp;
};
protoOf(findNext$1$groups$1).r8 = function (name) {
  // Inline function 'kotlin.js.asDynamic' call
  var tmp0_elvis_lhs = this.v8_1.groups;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Capturing group with name {' + name + '} does not exist. No named capturing group was defined in Regex');
  } else {
    tmp = tmp0_elvis_lhs;
  }
  var groups = tmp;
  if (!_no_name_provided_$hasOwnPrototypeProperty_q39zv4(this.w8_1, groups, name))
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Capturing group with name {' + name + '} does not exist');
  var value = groups[name];
  var tmp_0;
  if (value == undefined) {
    tmp_0 = null;
  } else {
    var tmp_1 = ensureNotNull(value);
    tmp_0 = new MatchGroup(typeof tmp_1 === 'string' ? tmp_1 : THROW_CCE());
  }
  return tmp_0;
};
function findNext$1$groupValues$1($match) {
  _no_name_provided_$static_init_9bznye();
  this.e9_1 = $match;
  AbstractList.call(this);
}
protoOf(findNext$1$groupValues$1).l = function () {
  return this.e9_1.length;
};
protoOf(findNext$1$groupValues$1).m = function (index) {
  // Inline function 'kotlin.js.get' call
  // Inline function 'kotlin.js.asDynamic' call
  var tmp0_elvis_lhs = this.e9_1[index];
  return tmp0_elvis_lhs == null ? '' : tmp0_elvis_lhs;
};
function findNext$1($range, $match, $nextPattern, $input) {
  this.a9_1 = $range;
  this.b9_1 = $match;
  this.c9_1 = $nextPattern;
  this.d9_1 = $input;
  this.x8_1 = $range;
  this.y8_1 = new findNext$1$groups$1($match, this);
  this.z8_1 = null;
}
protoOf(findNext$1).i8 = function () {
  return this.x8_1;
};
protoOf(findNext$1).p8 = function () {
  return this.y8_1;
};
protoOf(findNext$1).f9 = function () {
  if (this.z8_1 == null) {
    this.z8_1 = new findNext$1$groupValues$1(this.b9_1);
  }
  return ensureNotNull(this.z8_1);
};
protoOf(findNext$1).k = function () {
  return findNext(this.c9_1, this.d9_1, this.a9_1.n() ? _no_name_provided_$advanceToNextCharacter_i4nswc(this, this.a9_1.m8()) : this.a9_1.n8() + 1 | 0, this.c9_1);
};
var STRING_CASE_INSENSITIVE_ORDER;
function substring(_this__u8e3s4, startIndex) {
  _init_properties_stringJs_kt__bg7zye();
  // Inline function 'kotlin.js.asDynamic' call
  return _this__u8e3s4.substring(startIndex);
}
function substring_0(_this__u8e3s4, startIndex, endIndex) {
  _init_properties_stringJs_kt__bg7zye();
  // Inline function 'kotlin.js.asDynamic' call
  return _this__u8e3s4.substring(startIndex, endIndex);
}
function compareTo_0(_this__u8e3s4, other, ignoreCase) {
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  _init_properties_stringJs_kt__bg7zye();
  if (ignoreCase) {
    var n1 = _this__u8e3s4.length;
    var n2 = other.length;
    // Inline function 'kotlin.comparisons.minOf' call
    var min = Math.min(n1, n2);
    if (min === 0)
      return n1 - n2 | 0;
    var inductionVariable = 0;
    if (inductionVariable < min)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var thisChar = charCodeAt(_this__u8e3s4, index);
        var otherChar = charCodeAt(other, index);
        if (!(thisChar === otherChar)) {
          thisChar = uppercaseChar(thisChar);
          otherChar = uppercaseChar(otherChar);
          if (!(thisChar === otherChar)) {
            // Inline function 'kotlin.text.lowercaseChar' call
            // Inline function 'kotlin.text.lowercase' call
            var this_0 = thisChar;
            // Inline function 'kotlin.js.asDynamic' call
            // Inline function 'kotlin.js.unsafeCast' call
            var tmp$ret$2 = toString(this_0).toLowerCase();
            thisChar = charCodeAt(tmp$ret$2, 0);
            // Inline function 'kotlin.text.lowercaseChar' call
            // Inline function 'kotlin.text.lowercase' call
            var this_1 = otherChar;
            // Inline function 'kotlin.js.asDynamic' call
            // Inline function 'kotlin.js.unsafeCast' call
            var tmp$ret$6 = toString(this_1).toLowerCase();
            otherChar = charCodeAt(tmp$ret$6, 0);
            if (!(thisChar === otherChar)) {
              return Char$compareTo_impl_dm7mnv(thisChar, otherChar);
            }
          }
        }
      }
       while (inductionVariable < min);
    return n1 - n2 | 0;
  } else {
    return compareTo(_this__u8e3s4, other);
  }
}
function sam$kotlin_Comparator$0(function_0) {
  this.g9_1 = function_0;
}
protoOf(sam$kotlin_Comparator$0).h9 = function (a, b) {
  return this.g9_1(a, b);
};
protoOf(sam$kotlin_Comparator$0).compare = function (a, b) {
  return this.h9(a, b);
};
protoOf(sam$kotlin_Comparator$0).c2 = function () {
  return this.g9_1;
};
protoOf(sam$kotlin_Comparator$0).equals = function (other) {
  var tmp;
  if (!(other == null) && isInterface(other, Comparator)) {
    var tmp_0;
    if (!(other == null) && isInterface(other, FunctionAdapter)) {
      tmp_0 = equals(this.c2(), other.c2());
    } else {
      tmp_0 = false;
    }
    tmp = tmp_0;
  } else {
    tmp = false;
  }
  return tmp;
};
protoOf(sam$kotlin_Comparator$0).hashCode = function () {
  return hashCode_0(this.c2());
};
function STRING_CASE_INSENSITIVE_ORDER$lambda(a, b) {
  _init_properties_stringJs_kt__bg7zye();
  return compareTo_0(a, b, true);
}
var properties_initialized_stringJs_kt_nta8o4;
function _init_properties_stringJs_kt__bg7zye() {
  var state = properties_initialized_stringJs_kt_nta8o4;
  if (!state)
    return Unit$instance;
  if (state === 2)
    staticInitializationFailureWithClassName();
  properties_initialized_stringJs_kt_nta8o4 = 0;
  try {
    var tmp = STRING_CASE_INSENSITIVE_ORDER$lambda;
    STRING_CASE_INSENSITIVE_ORDER = new sam$kotlin_Comparator$0(tmp);
  } catch ($p) {
    var reason = $p;
    properties_initialized_stringJs_kt_nta8o4 = 2;
    staticInitializationFailure(reason);
  }
}
function startsWith(_this__u8e3s4, prefix, ignoreCase) {
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  if (!ignoreCase) {
    // Inline function 'kotlin.text.nativeStartsWith' call
    // Inline function 'kotlin.js.asDynamic' call
    return _this__u8e3s4.startsWith(prefix, 0);
  } else
    return regionMatches(_this__u8e3s4, 0, prefix, 0, prefix.length, ignoreCase);
}
function regionMatches(_this__u8e3s4, thisOffset, other, otherOffset, length, ignoreCase) {
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  return regionMatchesImpl(_this__u8e3s4, thisOffset, other, otherOffset, length, ignoreCase);
}
function AbstractCollection$AbstractCollection$toString$lambda(this$0) {
  return function (it) {
    return it === this$0 ? '(this Collection)' : toString_0(it);
  };
}
function AbstractCollection() {
}
protoOf(AbstractCollection).j1 = function (element) {
  var tmp$ret$0;
  $l$block_0: {
    // Inline function 'kotlin.collections.any' call
    var tmp;
    if (isInterface(this, Collection)) {
      tmp = this.n();
    } else {
      tmp = false;
    }
    if (tmp) {
      tmp$ret$0 = false;
      break $l$block_0;
    }
    var _iterator__ex2g4s = this.i();
    while (_iterator__ex2g4s.j()) {
      var element_0 = _iterator__ex2g4s.k();
      if (equals(element_0, element)) {
        tmp$ret$0 = true;
        break $l$block_0;
      }
    }
    tmp$ret$0 = false;
  }
  return tmp$ret$0;
};
protoOf(AbstractCollection).k1 = function (elements) {
  var tmp$ret$0;
  $l$block_0: {
    // Inline function 'kotlin.collections.all' call
    var tmp;
    if (isInterface(elements, Collection)) {
      tmp = elements.n();
    } else {
      tmp = false;
    }
    if (tmp) {
      tmp$ret$0 = true;
      break $l$block_0;
    }
    var _iterator__ex2g4s = elements.i();
    while (_iterator__ex2g4s.j()) {
      var element = _iterator__ex2g4s.k();
      if (!this.j1(element)) {
        tmp$ret$0 = false;
        break $l$block_0;
      }
    }
    tmp$ret$0 = true;
  }
  return tmp$ret$0;
};
protoOf(AbstractCollection).n = function () {
  return this.l() === 0;
};
protoOf(AbstractCollection).toString = function () {
  return joinToString_0(this, ', ', '[', ']', VOID, VOID, AbstractCollection$AbstractCollection$toString$lambda(this));
};
protoOf(AbstractCollection).toArray = function () {
  return collectionToArray(this);
};
var AbstractList$Companion$instance;
function AbstractList$IteratorImpl($outer) {
  this.j9_1 = $outer;
  this.i9_1 = 0;
}
protoOf(AbstractList$IteratorImpl).j = function () {
  return this.i9_1 < this.j9_1.l();
};
protoOf(AbstractList$IteratorImpl).k = function () {
  if (!this.j())
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var _unary__edvuaz = this.i9_1;
  this.i9_1 = _unary__edvuaz + 1 | 0;
  return this.j9_1.m(_unary__edvuaz);
};
function AbstractList$Companion() {
  this.l2_1 = 2147483639;
}
protoOf(AbstractList$Companion).j3 = function (index, size) {
  if (index < 0 || index >= size) {
    throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('index: ' + index + ', size: ' + size);
  }
};
protoOf(AbstractList$Companion).k3 = function (index, size) {
  if (index < 0 || index > size) {
    throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('index: ' + index + ', size: ' + size);
  }
};
protoOf(AbstractList$Companion).m2 = function (fromIndex, toIndex, size) {
  if (fromIndex < 0 || toIndex > size) {
    throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('fromIndex: ' + fromIndex + ', toIndex: ' + toIndex + ', size: ' + size);
  }
  if (fromIndex > toIndex) {
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('fromIndex: ' + fromIndex + ' > toIndex: ' + toIndex);
  }
};
protoOf(AbstractList$Companion).r7 = function (startIndex, endIndex, size) {
  if (startIndex < 0 || endIndex > size) {
    throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('startIndex: ' + startIndex + ', endIndex: ' + endIndex + ', size: ' + size);
  }
  if (startIndex > endIndex) {
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('startIndex: ' + startIndex + ' > endIndex: ' + endIndex);
  }
};
protoOf(AbstractList$Companion).x4 = function (oldCapacity, minCapacity) {
  var newCapacity = oldCapacity + (oldCapacity >> 1) | 0;
  if ((newCapacity - minCapacity | 0) < 0)
    newCapacity = minCapacity;
  if ((newCapacity - 2147483639 | 0) > 0)
    newCapacity = minCapacity > 2147483639 ? 2147483647 : 2147483639;
  return newCapacity;
};
protoOf(AbstractList$Companion).w2 = function (c) {
  var hashCode = 1;
  var _iterator__ex2g4s = c.i();
  while (_iterator__ex2g4s.j()) {
    var e = _iterator__ex2g4s.k();
    var tmp1_elvis_lhs = e == null ? null : hashCode_0(e);
    hashCode = imul_0(31, hashCode) + (tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs) | 0;
  }
  return hashCode;
};
protoOf(AbstractList$Companion).v2 = function (c, other) {
  if (!(c.l() === other.l()))
    return false;
  var otherIterator = other.i();
  var _iterator__ex2g4s = c.i();
  while (_iterator__ex2g4s.j()) {
    var elem = _iterator__ex2g4s.k();
    var elemOther = otherIterator.k();
    if (!equals(elem, elemOther)) {
      return false;
    }
  }
  return true;
};
function AbstractList() {
  AbstractCollection.call(this);
}
protoOf(AbstractList).i = function () {
  return new AbstractList$IteratorImpl(this);
};
protoOf(AbstractList).equals = function (other) {
  if (other === this)
    return true;
  if (!(!(other == null) && isInterface(other, KtList)))
    return false;
  return AbstractList$Companion$instance.v2(this, other);
};
protoOf(AbstractList).hashCode = function () {
  return AbstractList$Companion$instance.w2(this);
};
var AbstractMap$Companion$instance;
function AbstractMap$values$1$iterator$1($entryIterator) {
  this.k9_1 = $entryIterator;
}
protoOf(AbstractMap$values$1$iterator$1).j = function () {
  return this.k9_1.j();
};
protoOf(AbstractMap$values$1$iterator$1).k = function () {
  return this.k9_1.k().m1();
};
function AbstractMap$toString($this, entry) {
  return AbstractMap$toString_0($this, entry.l1()) + '=' + AbstractMap$toString_0($this, entry.m1());
}
function AbstractMap$toString_0($this, o) {
  return o === $this ? '(this Map)' : toString_0(o);
}
function AbstractMap$implFindEntry($this, key) {
  var tmp0 = $this.r1();
  var tmp$ret$0;
  $l$block: {
    // Inline function 'kotlin.collections.firstOrNull' call
    var _iterator__ex2g4s = tmp0.i();
    while (_iterator__ex2g4s.j()) {
      var element = _iterator__ex2g4s.k();
      if (equals(element.l1(), key)) {
        tmp$ret$0 = element;
        break $l$block;
      }
    }
    tmp$ret$0 = null;
  }
  return tmp$ret$0;
}
function AbstractMap$Companion() {
}
function AbstractMap$AbstractMap$toString$lambda(this$0) {
  return function (it) {
    return AbstractMap$toString(this$0, it);
  };
}
function AbstractMap$values$1(this$0) {
  this.l9_1 = this$0;
  AbstractCollection.call(this);
}
protoOf(AbstractMap$values$1).u3 = function (element) {
  return this.l9_1.o1(element);
};
protoOf(AbstractMap$values$1).j1 = function (element) {
  if (!true)
    return false;
  return this.u3(element);
};
protoOf(AbstractMap$values$1).i = function () {
  var entryIterator = this.l9_1.r1().i();
  return new AbstractMap$values$1$iterator$1(entryIterator);
};
protoOf(AbstractMap$values$1).l = function () {
  return this.l9_1.l();
};
function AbstractMap() {
  this.d3_1 = null;
  this.e3_1 = null;
}
protoOf(AbstractMap).n1 = function (key) {
  return !(AbstractMap$implFindEntry(this, key) == null);
};
protoOf(AbstractMap).o1 = function (value) {
  var tmp0 = this.r1();
  var tmp$ret$0;
  $l$block_0: {
    // Inline function 'kotlin.collections.any' call
    var tmp;
    if (isInterface(tmp0, Collection)) {
      tmp = tmp0.n();
    } else {
      tmp = false;
    }
    if (tmp) {
      tmp$ret$0 = false;
      break $l$block_0;
    }
    var _iterator__ex2g4s = tmp0.i();
    while (_iterator__ex2g4s.j()) {
      var element = _iterator__ex2g4s.k();
      if (equals(element.m1(), value)) {
        tmp$ret$0 = true;
        break $l$block_0;
      }
    }
    tmp$ret$0 = false;
  }
  return tmp$ret$0;
};
protoOf(AbstractMap).f3 = function (entry) {
  if (!(!(entry == null) && isInterface(entry, Map$Entry)))
    return false;
  var key = entry.l1();
  var value = entry.m1();
  // Inline function 'kotlin.collections.get' call
  var ourValue = (isInterface(this, KtMap) ? this : THROW_CCE()).p1(key);
  if (!equals(value, ourValue)) {
    return false;
  }
  var tmp;
  if (ourValue == null) {
    // Inline function 'kotlin.collections.containsKey' call
    tmp = !(isInterface(this, KtMap) ? this : THROW_CCE()).n1(key);
  } else {
    tmp = false;
  }
  if (tmp) {
    return false;
  }
  return true;
};
protoOf(AbstractMap).equals = function (other) {
  if (other === this)
    return true;
  if (!(!(other == null) && isInterface(other, KtMap)))
    return false;
  if (!(this.l() === other.l()))
    return false;
  var tmp0 = other.r1();
  var tmp$ret$0;
  $l$block_0: {
    // Inline function 'kotlin.collections.all' call
    var tmp;
    if (isInterface(tmp0, Collection)) {
      tmp = tmp0.n();
    } else {
      tmp = false;
    }
    if (tmp) {
      tmp$ret$0 = true;
      break $l$block_0;
    }
    var _iterator__ex2g4s = tmp0.i();
    while (_iterator__ex2g4s.j()) {
      var element = _iterator__ex2g4s.k();
      if (!this.f3(element)) {
        tmp$ret$0 = false;
        break $l$block_0;
      }
    }
    tmp$ret$0 = true;
  }
  return tmp$ret$0;
};
protoOf(AbstractMap).p1 = function (key) {
  var tmp0_safe_receiver = AbstractMap$implFindEntry(this, key);
  return tmp0_safe_receiver == null ? null : tmp0_safe_receiver.m1();
};
protoOf(AbstractMap).hashCode = function () {
  return hashCode_0(this.r1());
};
protoOf(AbstractMap).n = function () {
  return this.l() === 0;
};
protoOf(AbstractMap).l = function () {
  return this.r1().l();
};
protoOf(AbstractMap).toString = function () {
  var tmp = this.r1();
  return joinToString_0(tmp, ', ', '{', '}', VOID, VOID, AbstractMap$AbstractMap$toString$lambda(this));
};
protoOf(AbstractMap).q1 = function () {
  if (this.e3_1 == null) {
    this.e3_1 = new AbstractMap$values$1(this);
  }
  return ensureNotNull(this.e3_1);
};
var AbstractSet$Companion$instance;
function AbstractSet$Companion() {
}
protoOf(AbstractSet$Companion).h3 = function (c) {
  var hashCode = 0;
  var _iterator__ex2g4s = c.i();
  while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    var tmp1_elvis_lhs = element == null ? null : hashCode_0(element);
    hashCode = hashCode + (tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs) | 0;
  }
  return hashCode;
};
protoOf(AbstractSet$Companion).g3 = function (c, other) {
  if (!(c.l() === other.l()))
    return false;
  return c.k1(other);
};
var ArrayDeque$Companion$instance;
function ArrayDeque$Companion$getInstance() {
  ArrayDeque$static_init();
  return ArrayDeque$Companion$instance;
}
var ArrayDeque$static_init_state;
function ArrayDeque$static_init() {
  var state = ArrayDeque$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(ArrayDeque);
  }
  ArrayDeque$static_init_state = 0;
  try {
    if (ArrayDeque$Companion$instance == null)
      new ArrayDeque$Companion();
  } catch ($p) {
    var reason = $p;
    ArrayDeque$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
function ArrayDeque$ArrayDeque_init_$Init$($this) {
  ArrayDeque$static_init();
  AbstractMutableList.call($this);
  ArrayDeque.call($this);
  $this.o9_1 = ArrayDeque$Companion$getInstance().q9_1;
  return $this;
}
function ArrayDeque$ArrayDeque_init_$Create$() {
  return ArrayDeque$ArrayDeque_init_$Init$(objectCreate(protoOf(ArrayDeque)));
}
function ArrayDeque$ensureCapacity($this, minCapacity) {
  if (minCapacity < 0)
    throw IllegalStateException$IllegalStateException_init_$Create$_0('Deque is too big.');
  if (minCapacity <= $this.o9_1.length)
    return Unit$instance;
  if ($this.o9_1 === ArrayDeque$Companion$getInstance().q9_1) {
    // Inline function 'kotlin.arrayOfNulls' call
    var size = coerceAtLeast(minCapacity, 10);
    $this.o9_1 = Array(size);
    return Unit$instance;
  }
  var newCapacity = AbstractList$Companion$instance.x4($this.o9_1.length, minCapacity);
  ArrayDeque$copyElements($this, newCapacity);
}
function ArrayDeque$copyElements($this, newCapacity) {
  // Inline function 'kotlin.arrayOfNulls' call
  var newElements = Array(newCapacity);
  var tmp0 = $this.o9_1;
  var tmp6 = $this.n9_1;
  // Inline function 'kotlin.collections.copyInto' call
  var endIndex = $this.o9_1.length;
  arrayCopy(tmp0, newElements, 0, tmp6, endIndex);
  var tmp0_0 = $this.o9_1;
  var tmp4 = $this.o9_1.length - $this.n9_1 | 0;
  // Inline function 'kotlin.collections.copyInto' call
  var endIndex_0 = $this.n9_1;
  arrayCopy(tmp0_0, newElements, tmp4, 0, endIndex_0);
  $this.n9_1 = 0;
  $this.o9_1 = newElements;
}
function ArrayDeque$positiveMod($this, index) {
  return index >= $this.o9_1.length ? index - $this.o9_1.length | 0 : index;
}
function ArrayDeque$decremented($this, index) {
  return index === 0 ? get_lastIndex($this.o9_1) : index - 1 | 0;
}
function ArrayDeque$copyCollectionElements($this, internalIndex, elements) {
  var iterator = elements.i();
  var inductionVariable = internalIndex;
  var last = $this.o9_1.length;
  if (inductionVariable < last)
    $l$loop: do {
      var index = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      if (!iterator.j())
        break $l$loop;
      $this.o9_1[index] = iterator.k();
    }
     while (inductionVariable < last);
  var inductionVariable_0 = 0;
  var last_0 = $this.n9_1;
  if (inductionVariable_0 < last_0)
    $l$loop_0: do {
      var index_0 = inductionVariable_0;
      inductionVariable_0 = inductionVariable_0 + 1 | 0;
      if (!iterator.j())
        break $l$loop_0;
      $this.o9_1[index_0] = iterator.k();
    }
     while (inductionVariable_0 < last_0);
  $this.p9_1 = $this.p9_1 + elements.l() | 0;
}
function ArrayDeque$registerModification($this) {
  $this.s2_1 = $this.s2_1 + 1 | 0;
}
function ArrayDeque$Companion() {
  ArrayDeque$Companion$instance = this;
  // Inline function 'kotlin.emptyArray' call
  this.q9_1 = [];
  this.r9_1 = 10;
}
protoOf(ArrayDeque).l = function () {
  return this.p9_1;
};
protoOf(ArrayDeque).n = function () {
  return this.p9_1 === 0;
};
protoOf(ArrayDeque).s9 = function (element) {
  ArrayDeque$registerModification(this);
  ArrayDeque$ensureCapacity(this, this.p9_1 + 1 | 0);
  this.n9_1 = ArrayDeque$decremented(this, this.n9_1);
  this.o9_1[this.n9_1] = element;
  this.p9_1 = this.p9_1 + 1 | 0;
};
protoOf(ArrayDeque).t9 = function (element) {
  ArrayDeque$registerModification(this);
  ArrayDeque$ensureCapacity(this, this.p9_1 + 1 | 0);
  var tmp = this.o9_1;
  // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
  var index = this.p9_1;
  tmp[ArrayDeque$positiveMod(this, this.n9_1 + index | 0)] = element;
  this.p9_1 = this.p9_1 + 1 | 0;
};
protoOf(ArrayDeque).u9 = function () {
  if (this.n())
    throw NoSuchElementException$NoSuchElementException_init_$Create$_0('ArrayDeque is empty.');
  ArrayDeque$registerModification(this);
  // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
  var index = get_lastIndex_0(this);
  var internalLastIndex = ArrayDeque$positiveMod(this, this.n9_1 + index | 0);
  // Inline function 'kotlin.collections.ArrayDeque.internalGet' call
  var element = this.o9_1[internalLastIndex];
  this.o9_1[internalLastIndex] = null;
  this.p9_1 = this.p9_1 - 1 | 0;
  return element;
};
protoOf(ArrayDeque).h = function (element) {
  this.t9(element);
  return true;
};
protoOf(ArrayDeque).t2 = function (index, element) {
  AbstractList$Companion$instance.k3(index, this.p9_1);
  if (index === this.p9_1) {
    this.t9(element);
    return Unit$instance;
  } else if (index === 0) {
    this.s9(element);
    return Unit$instance;
  }
  ArrayDeque$registerModification(this);
  ArrayDeque$ensureCapacity(this, this.p9_1 + 1 | 0);
  // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
  var internalIndex = ArrayDeque$positiveMod(this, this.n9_1 + index | 0);
  if (index < (this.p9_1 + 1 | 0) >> 1) {
    var decrementedInternalIndex = ArrayDeque$decremented(this, internalIndex);
    var decrementedHead = ArrayDeque$decremented(this, this.n9_1);
    if (decrementedInternalIndex >= this.n9_1) {
      this.o9_1[decrementedHead] = this.o9_1[this.n9_1];
      var tmp0 = this.o9_1;
      var tmp2 = this.o9_1;
      var tmp4 = this.n9_1;
      var tmp6 = this.n9_1 + 1 | 0;
      // Inline function 'kotlin.collections.copyInto' call
      var endIndex = decrementedInternalIndex + 1 | 0;
      arrayCopy(tmp0, tmp2, tmp4, tmp6, endIndex);
    } else {
      var tmp0_0 = this.o9_1;
      var tmp2_0 = this.o9_1;
      var tmp4_0 = this.n9_1 - 1 | 0;
      var tmp6_0 = this.n9_1;
      // Inline function 'kotlin.collections.copyInto' call
      var endIndex_0 = this.o9_1.length;
      arrayCopy(tmp0_0, tmp2_0, tmp4_0, tmp6_0, endIndex_0);
      this.o9_1[this.o9_1.length - 1 | 0] = this.o9_1[0];
      var tmp0_1 = this.o9_1;
      var tmp2_1 = this.o9_1;
      // Inline function 'kotlin.collections.copyInto' call
      var endIndex_1 = decrementedInternalIndex + 1 | 0;
      arrayCopy(tmp0_1, tmp2_1, 0, 1, endIndex_1);
    }
    this.o9_1[decrementedInternalIndex] = element;
    this.n9_1 = decrementedHead;
  } else {
    // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
    var index_0 = this.p9_1;
    var tail = ArrayDeque$positiveMod(this, this.n9_1 + index_0 | 0);
    if (internalIndex < tail) {
      var tmp0_2 = this.o9_1;
      var tmp2_2 = this.o9_1;
      // Inline function 'kotlin.collections.copyInto' call
      var destinationOffset = internalIndex + 1 | 0;
      arrayCopy(tmp0_2, tmp2_2, destinationOffset, internalIndex, tail);
    } else {
      var tmp0_3 = this.o9_1;
      // Inline function 'kotlin.collections.copyInto' call
      var destination = this.o9_1;
      arrayCopy(tmp0_3, destination, 1, 0, tail);
      this.o9_1[0] = this.o9_1[this.o9_1.length - 1 | 0];
      var tmp0_4 = this.o9_1;
      var tmp2_3 = this.o9_1;
      var tmp4_1 = internalIndex + 1 | 0;
      // Inline function 'kotlin.collections.copyInto' call
      var endIndex_2 = this.o9_1.length - 1 | 0;
      arrayCopy(tmp0_4, tmp2_3, tmp4_1, internalIndex, endIndex_2);
    }
    this.o9_1[internalIndex] = element;
  }
  this.p9_1 = this.p9_1 + 1 | 0;
};
protoOf(ArrayDeque).r = function (elements) {
  if (elements.n())
    return false;
  ArrayDeque$registerModification(this);
  ArrayDeque$ensureCapacity(this, this.p9_1 + elements.l() | 0);
  // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
  var index = this.p9_1;
  var tmp$ret$0 = ArrayDeque$positiveMod(this, this.n9_1 + index | 0);
  ArrayDeque$copyCollectionElements(this, tmp$ret$0, elements);
  return true;
};
protoOf(ArrayDeque).m = function (index) {
  AbstractList$Companion$instance.j3(index, this.p9_1);
  // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
  // Inline function 'kotlin.collections.ArrayDeque.internalGet' call
  var internalIndex = ArrayDeque$positiveMod(this, this.n9_1 + index | 0);
  return this.o9_1[internalIndex];
};
protoOf(ArrayDeque).n2 = function (index, element) {
  AbstractList$Companion$instance.j3(index, this.p9_1);
  // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
  var internalIndex = ArrayDeque$positiveMod(this, this.n9_1 + index | 0);
  // Inline function 'kotlin.collections.ArrayDeque.internalGet' call
  var oldElement = this.o9_1[internalIndex];
  this.o9_1[internalIndex] = element;
  return oldElement;
};
protoOf(ArrayDeque).j1 = function (element) {
  return !(this.u2(element) === -1);
};
protoOf(ArrayDeque).u2 = function (element) {
  // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
  var index = this.p9_1;
  var tail = ArrayDeque$positiveMod(this, this.n9_1 + index | 0);
  if (this.n9_1 < tail) {
    var inductionVariable = this.n9_1;
    if (inductionVariable < tail)
      do {
        var index_0 = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        if (equals(element, this.o9_1[index_0]))
          return index_0 - this.n9_1 | 0;
      }
       while (inductionVariable < tail);
  } else {
    var tmp;
    // Inline function 'kotlin.collections.isNotEmpty' call
    if (!this.n()) {
      tmp = this.n9_1 >= tail;
    } else {
      tmp = false;
    }
    if (tmp) {
      var inductionVariable_0 = this.n9_1;
      var last = this.o9_1.length;
      if (inductionVariable_0 < last)
        do {
          var index_1 = inductionVariable_0;
          inductionVariable_0 = inductionVariable_0 + 1 | 0;
          if (equals(element, this.o9_1[index_1]))
            return index_1 - this.n9_1 | 0;
        }
         while (inductionVariable_0 < last);
      var inductionVariable_1 = 0;
      if (inductionVariable_1 < tail)
        do {
          var index_2 = inductionVariable_1;
          inductionVariable_1 = inductionVariable_1 + 1 | 0;
          if (equals(element, this.o9_1[index_2]))
            return (index_2 + this.o9_1.length | 0) - this.n9_1 | 0;
        }
         while (inductionVariable_1 < tail);
    }
  }
  return -1;
};
protoOf(ArrayDeque).v9 = function (array) {
  var tmp = array.length >= this.p9_1 ? array : arrayOfNulls(array, this.p9_1);
  var dest = isArray(tmp) ? tmp : THROW_CCE();
  // Inline function 'kotlin.collections.ArrayDeque.internalIndex' call
  var index = this.p9_1;
  var tail = ArrayDeque$positiveMod(this, this.n9_1 + index | 0);
  if (this.n9_1 < tail) {
    var tmp0 = this.o9_1;
    // Inline function 'kotlin.collections.copyInto' call
    var startIndex = this.n9_1;
    arrayCopy(tmp0, dest, 0, startIndex, tail);
  } else {
    // Inline function 'kotlin.collections.isNotEmpty' call
    if (!this.n()) {
      var tmp0_0 = this.o9_1;
      var tmp6 = this.n9_1;
      // Inline function 'kotlin.collections.copyInto' call
      var endIndex = this.o9_1.length;
      arrayCopy(tmp0_0, dest, 0, tmp6, endIndex);
      var tmp0_1 = this.o9_1;
      // Inline function 'kotlin.collections.copyInto' call
      var destinationOffset = this.o9_1.length - this.n9_1 | 0;
      arrayCopy(tmp0_1, dest, destinationOffset, 0, tail);
    }
  }
  var tmp_0 = terminateCollectionToArray(this.p9_1, dest);
  return isArray(tmp_0) ? tmp_0 : THROW_CCE();
};
protoOf(ArrayDeque).l3 = function () {
  // Inline function 'kotlin.arrayOfNulls' call
  var size = this.p9_1;
  var tmp$ret$0 = Array(size);
  return this.v9(tmp$ret$0);
};
protoOf(ArrayDeque).toArray = function () {
  return this.l3();
};
function ArrayDeque() {
  ArrayDeque$Companion$getInstance();
  ArrayDeque$static_init();
  this.n9_1 = 0;
  this.p9_1 = 0;
}
function get_lastIndex_0(_this__u8e3s4) {
  return _this__u8e3s4.l() - 1 | 0;
}
function throwIndexOverflow() {
  throw ArithmeticException$ArithmeticException_init_$Create$_0('Index overflow has happened.');
}
function collectionToArrayCommonImpl(collection) {
  if (collection.n()) {
    // Inline function 'kotlin.emptyArray' call
    return [];
  }
  // Inline function 'kotlin.arrayOfNulls' call
  var size = collection.l();
  var destination = Array(size);
  var iterator = collection.i();
  var index = 0;
  while (iterator.j()) {
    var _unary__edvuaz = index;
    index = _unary__edvuaz + 1 | 0;
    destination[_unary__edvuaz] = iterator.k();
  }
  return destination;
}
function listOf_0(elements) {
  return elements.length > 0 ? asList(elements) : emptyList();
}
function get_indices(_this__u8e3s4) {
  return numberRangeToNumber(0, _this__u8e3s4.l() - 1 | 0);
}
function emptyList() {
  return EmptyList$getInstance();
}
function listOfNotNull(elements) {
  return filterNotNull(elements);
}
var EmptyList$instance;
function EmptyList$getInstance() {
  if (EmptyList$instance == null)
    new EmptyList();
  return EmptyList$instance;
}
function EmptyList() {
  EmptyList$instance = this;
  this.w9_1 = new Long(-1478467534, -1720727600);
}
protoOf(EmptyList).equals = function (other) {
  var tmp;
  if (!(other == null) && isInterface(other, KtList)) {
    tmp = other.n();
  } else {
    tmp = false;
  }
  return tmp;
};
protoOf(EmptyList).hashCode = function () {
  return 1;
};
protoOf(EmptyList).toString = function () {
  return '[]';
};
protoOf(EmptyList).l = function () {
  return 0;
};
protoOf(EmptyList).n = function () {
  return true;
};
protoOf(EmptyList).x9 = function (element) {
  return false;
};
protoOf(EmptyList).j1 = function (element) {
  if (!false)
    return false;
  var tmp = ensureNotNull(element);
  var tmp_0;
  if (false) {
    tmp_0 = tmp;
  } else {
    tmp_0 = THROW_CCE();
  }
  return this.x9(tmp_0);
};
protoOf(EmptyList).m = function (index) {
  throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0("Empty list doesn't contain element at index " + index + '.');
};
protoOf(EmptyList).i = function () {
  return EmptyIterator$instance;
};
var EmptyIterator$instance;
function EmptyIterator() {
}
protoOf(EmptyIterator).j = function () {
  return false;
};
protoOf(EmptyIterator).k = function () {
  throw NoSuchElementException$NoSuchElementException_init_$Create$();
};
function optimizeReadOnlyList(_this__u8e3s4) {
  switch (_this__u8e3s4.l()) {
    case 0:
      return emptyList();
    case 1:
      return listOf(_this__u8e3s4.m(0));
    default:
      return _this__u8e3s4;
  }
}
function collectionSizeOrDefault(_this__u8e3s4, default_0) {
  var tmp;
  if (isInterface(_this__u8e3s4, Collection)) {
    tmp = _this__u8e3s4.l();
  } else {
    tmp = default_0;
  }
  return tmp;
}
function getOrImplicitDefault(_this__u8e3s4, key) {
  if (isInterface(_this__u8e3s4, MapWithDefault))
    return _this__u8e3s4.y9(key);
  var tmp$ret$0;
  $l$block_0: {
    // Inline function 'kotlin.collections.getOrElseIfMissing' call
    var value = _this__u8e3s4.p1(key);
    if (value == null && !_this__u8e3s4.n1(key)) {
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0('Key ' + toString_0(key) + ' is missing in the map.');
    } else {
      tmp$ret$0 = value;
      break $l$block_0;
    }
  }
  return tmp$ret$0;
}
function MapWithDefault() {
}
function mapOf(pairs) {
  return pairs.length > 0 ? toMap(pairs, LinkedHashMap$LinkedHashMap_init_$Create$_0(mapCapacity(pairs.length))) : emptyMap();
}
function getValue(_this__u8e3s4, key) {
  return getOrImplicitDefault(_this__u8e3s4, key);
}
function toMap(_this__u8e3s4, destination) {
  // Inline function 'kotlin.apply' call
  putAll(destination, _this__u8e3s4);
  return destination;
}
function emptyMap() {
  var tmp = EmptyMap$getInstance();
  return isInterface(tmp, KtMap) ? tmp : THROW_CCE();
}
function putAll(_this__u8e3s4, pairs) {
  var inductionVariable = 0;
  var last = pairs.length;
  while (inductionVariable < last) {
    var _destruct__k2r9zo = pairs[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    var key = _destruct__k2r9zo.ba();
    var value = _destruct__k2r9zo.ca();
    _this__u8e3s4.c3(key, value);
  }
}
var EmptyMap$instance;
function EmptyMap$getInstance() {
  if (EmptyMap$instance == null)
    new EmptyMap();
  return EmptyMap$instance;
}
function EmptyMap() {
  EmptyMap$instance = this;
  this.da_1 = new Long(-888910638, 1920087921);
}
protoOf(EmptyMap).equals = function (other) {
  var tmp;
  if (!(other == null) && isInterface(other, KtMap)) {
    tmp = other.n();
  } else {
    tmp = false;
  }
  return tmp;
};
protoOf(EmptyMap).hashCode = function () {
  return 0;
};
protoOf(EmptyMap).toString = function () {
  return '{}';
};
protoOf(EmptyMap).l = function () {
  return 0;
};
protoOf(EmptyMap).n = function () {
  return true;
};
protoOf(EmptyMap).ea = function (key) {
  return false;
};
protoOf(EmptyMap).n1 = function (key) {
  if (!true)
    return false;
  return this.ea(key);
};
protoOf(EmptyMap).fa = function (key) {
  return null;
};
protoOf(EmptyMap).p1 = function (key) {
  if (!true)
    return null;
  return this.fa(key);
};
protoOf(EmptyMap).r1 = function () {
  return EmptySet$getInstance();
};
protoOf(EmptyMap).q1 = function () {
  return EmptyList$getInstance();
};
function addAll(_this__u8e3s4, elements) {
  if (isInterface(elements, Collection))
    return _this__u8e3s4.r(elements);
  else {
    var result = false;
    var _iterator__ex2g4s = elements.i();
    while (_iterator__ex2g4s.j()) {
      var item = _iterator__ex2g4s.k();
      if (_this__u8e3s4.h(item))
        result = true;
    }
    return result;
  }
}
function IntIterator() {
}
protoOf(IntIterator).k = function () {
  return this.ga();
};
function generateSequence(seedFunction, nextFunction) {
  return new GeneratorSequence(seedFunction, nextFunction);
}
function emptySequence() {
  return EmptySequence$instance;
}
function DropTakeSequence() {
}
function TakeSequence$iterator$1(this$0) {
  this.ha_1 = this$0.ka_1;
  this.ia_1 = this$0.ja_1.i();
}
protoOf(TakeSequence$iterator$1).k = function () {
  if (this.ha_1 === 0)
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  this.ha_1 = this.ha_1 - 1 | 0;
  return this.ia_1.k();
};
protoOf(TakeSequence$iterator$1).j = function () {
  return this.ha_1 > 0 && this.ia_1.j();
};
function TakeSequence(sequence, count) {
  this.ja_1 = sequence;
  this.ka_1 = count;
  // Inline function 'kotlin.require' call
  if (!(this.ka_1 >= 0)) {
    var message = 'count must be non-negative, but was ' + this.ka_1 + '.';
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
}
protoOf(TakeSequence).v = function (n) {
  return n >= this.ka_1 ? this : new TakeSequence(this.ja_1, n);
};
protoOf(TakeSequence).i = function () {
  return new TakeSequence$iterator$1(this);
};
function TransformingSequence$iterator$1(this$0) {
  this.ma_1 = this$0;
  this.la_1 = this$0.na_1.i();
}
protoOf(TransformingSequence$iterator$1).k = function () {
  return this.ma_1.oa_1(this.la_1.k());
};
protoOf(TransformingSequence$iterator$1).j = function () {
  return this.la_1.j();
};
function TransformingSequence(sequence, transformer) {
  this.na_1 = sequence;
  this.oa_1 = transformer;
}
protoOf(TransformingSequence).i = function () {
  return new TransformingSequence$iterator$1(this);
};
function _no_name_provided_$calcNext_xsrigz($this) {
  $this.pa_1 = $this.qa_1 === -2 ? $this.ra_1.sa_1() : $this.ra_1.ta_1(ensureNotNull($this.pa_1));
  $this.qa_1 = $this.pa_1 == null ? 0 : 1;
}
function GeneratorSequence$iterator$1(this$0) {
  this.ra_1 = this$0;
  this.pa_1 = null;
  this.qa_1 = -2;
}
protoOf(GeneratorSequence$iterator$1).k = function () {
  if (this.qa_1 < 0) {
    _no_name_provided_$calcNext_xsrigz(this);
  }
  if (this.qa_1 === 0)
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var result = ensureNotNull(this.pa_1);
  this.qa_1 = -1;
  return result;
};
protoOf(GeneratorSequence$iterator$1).j = function () {
  if (this.qa_1 < 0) {
    _no_name_provided_$calcNext_xsrigz(this);
  }
  return this.qa_1 === 1;
};
function GeneratorSequence(getInitialValue, getNextValue) {
  this.sa_1 = getInitialValue;
  this.ta_1 = getNextValue;
}
protoOf(GeneratorSequence).i = function () {
  return new GeneratorSequence$iterator$1(this);
};
var EmptySequence$instance;
function EmptySequence() {
}
protoOf(EmptySequence).i = function () {
  return EmptyIterator$instance;
};
protoOf(EmptySequence).v = function (n) {
  return EmptySequence$instance;
};
function emptySet() {
  return EmptySet$getInstance();
}
function optimizeReadOnlySet(_this__u8e3s4) {
  switch (_this__u8e3s4.l()) {
    case 0:
      return emptySet();
    case 1:
      return setOf(_this__u8e3s4.i().k());
    default:
      return _this__u8e3s4;
  }
}
var EmptySet$instance;
function EmptySet$getInstance() {
  if (EmptySet$instance == null)
    new EmptySet();
  return EmptySet$instance;
}
function EmptySet() {
  EmptySet$instance = this;
  this.ua_1 = new Long(1993859828, 793161749);
}
protoOf(EmptySet).equals = function (other) {
  var tmp;
  if (!(other == null) && isInterface(other, KtSet)) {
    tmp = other.n();
  } else {
    tmp = false;
  }
  return tmp;
};
protoOf(EmptySet).hashCode = function () {
  return 0;
};
protoOf(EmptySet).toString = function () {
  return '[]';
};
protoOf(EmptySet).l = function () {
  return 0;
};
protoOf(EmptySet).n = function () {
  return true;
};
protoOf(EmptySet).x9 = function (element) {
  return false;
};
protoOf(EmptySet).j1 = function (element) {
  if (!false)
    return false;
  var tmp = ensureNotNull(element);
  var tmp_0;
  if (false) {
    tmp_0 = tmp;
  } else {
    tmp_0 = THROW_CCE();
  }
  return this.x9(tmp_0);
};
protoOf(EmptySet).va = function (elements) {
  return elements.n();
};
protoOf(EmptySet).k1 = function (elements) {
  return this.va(elements);
};
protoOf(EmptySet).i = function () {
  return EmptyIterator$instance;
};
function hashSetOf(elements) {
  return toCollection(elements, HashSet$HashSet_init_$Create$_0(mapCapacity(elements.length)));
}
function naturalOrder() {
  return isInterface(NaturalOrderComparator$instance, Comparator) ? NaturalOrderComparator$instance : THROW_CCE();
}
var NaturalOrderComparator$instance;
function NaturalOrderComparator() {
}
protoOf(NaturalOrderComparator).wa = function (a, b) {
  return compareTo(a, b);
};
protoOf(NaturalOrderComparator).compare = function (a, b) {
  var tmp = ensureNotNull(a);
  var tmp_0 = isComparable(tmp) ? tmp : THROW_CCE();
  var tmp_1 = ensureNotNull(b);
  return this.wa(tmp_0, isComparable(tmp_1) ? tmp_1 : THROW_CCE());
};
function getProgressionLastElement(start, end, step) {
  var tmp;
  if (step > 0) {
    tmp = start >= end ? end : end - differenceModulo(end, start, step) | 0;
  } else if (step < 0) {
    tmp = start <= end ? end : end + differenceModulo(start, end, -step | 0) | 0;
  } else {
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Step is zero.');
  }
  return tmp;
}
function differenceModulo(a, b, c) {
  return mod(mod(a, c) - mod(b, c) | 0, c);
}
function mod(a, b) {
  var mod = a % b | 0;
  return mod >= 0 ? mod : mod + b | 0;
}
var IntRange$Companion$instance;
function IntRange$Companion$getInstance() {
  IntRange$static_init();
  return IntRange$Companion$instance;
}
var IntRange$static_init_state;
function IntRange$static_init() {
  var state = IntRange$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(IntRange);
  }
  IntRange$static_init_state = 0;
  try {
    if (IntRange$Companion$instance == null)
      new IntRange$Companion();
  } catch ($p) {
    var reason = $p;
    IntRange$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
function IntRange$Companion() {
  IntRange$Companion$instance = this;
  this.t_1 = new IntRange(1, 0);
}
function IntRange(start, endInclusive) {
  IntRange$Companion$getInstance();
  IntRange$static_init();
  IntProgression.call(this, start, endInclusive, 1);
}
protoOf(IntRange).m8 = function () {
  return this.xa_1;
};
protoOf(IntRange).n8 = function () {
  return this.ya_1;
};
protoOf(IntRange).n = function () {
  return this.xa_1 > this.ya_1;
};
protoOf(IntRange).equals = function (other) {
  return protoOf(IntProgression).equals.call(this, other);
};
protoOf(IntRange).hashCode = function () {
  return protoOf(IntProgression).hashCode.call(this);
};
protoOf(IntRange).toString = function () {
  return '' + this.xa_1 + '..' + this.ya_1;
};
function IntProgressionIterator(first, last, step) {
  IntIterator.call(this);
  this.ab_1 = step;
  this.bb_1 = last;
  this.cb_1 = this.ab_1 > 0 ? first <= last : first >= last;
  this.db_1 = this.cb_1 ? first : this.bb_1;
}
protoOf(IntProgressionIterator).j = function () {
  return this.cb_1;
};
protoOf(IntProgressionIterator).ga = function () {
  var value = this.db_1;
  if (value === this.bb_1) {
    if (!this.cb_1)
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    this.cb_1 = false;
  } else {
    this.db_1 = this.db_1 + this.ab_1 | 0;
  }
  return value;
};
var IntProgression$Companion$instance;
function IntProgression$Companion() {
}
protoOf(IntProgression$Companion).u = function (rangeStart, rangeEnd, step) {
  return new IntProgression(rangeStart, rangeEnd, step);
};
function IntProgression(start, endInclusive, step) {
  if (step === 0)
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Step must be non-zero.');
  if (step === -2147483648)
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Step must be greater than Int.MIN_VALUE to avoid overflow on negation.');
  this.xa_1 = start;
  this.ya_1 = getProgressionLastElement(start, endInclusive, step);
  this.za_1 = step;
}
protoOf(IntProgression).i = function () {
  return new IntProgressionIterator(this.xa_1, this.ya_1, this.za_1);
};
protoOf(IntProgression).n = function () {
  return this.za_1 > 0 ? this.xa_1 > this.ya_1 : this.xa_1 < this.ya_1;
};
protoOf(IntProgression).equals = function (other) {
  var tmp;
  if (other instanceof IntProgression) {
    tmp = this.n() && other.n() || (this.xa_1 === other.xa_1 && this.ya_1 === other.ya_1 && this.za_1 === other.za_1);
  } else {
    tmp = false;
  }
  return tmp;
};
protoOf(IntProgression).hashCode = function () {
  return this.n() ? -1 : imul_0(31, imul_0(31, this.xa_1) + this.ya_1 | 0) + this.za_1 | 0;
};
protoOf(IntProgression).toString = function () {
  return this.za_1 > 0 ? '' + this.xa_1 + '..' + this.ya_1 + ' step ' + this.za_1 : '' + this.xa_1 + ' downTo ' + this.ya_1 + ' step ' + (-this.za_1 | 0);
};
function appendElement(_this__u8e3s4, element, transform) {
  if (!(transform == null))
    _this__u8e3s4.g(transform(element));
  else {
    if (element == null || isCharSequence(element))
      _this__u8e3s4.g(element);
    else {
      if (element instanceof Char)
        _this__u8e3s4.z5(element.x_1);
      else {
        _this__u8e3s4.g(toString_1(element));
      }
    }
  }
}
function equals_0(_this__u8e3s4, other, ignoreCase) {
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  if (_this__u8e3s4 === other)
    return true;
  if (!ignoreCase)
    return false;
  var thisUpper = uppercaseChar(_this__u8e3s4);
  var otherUpper = uppercaseChar(other);
  var tmp;
  if (thisUpper === otherUpper) {
    tmp = true;
  } else {
    // Inline function 'kotlin.text.lowercaseChar' call
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    var tmp$ret$1 = toString(thisUpper).toLowerCase();
    var tmp_0 = charCodeAt(tmp$ret$1, 0);
    // Inline function 'kotlin.text.lowercaseChar' call
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    var tmp$ret$5 = toString(otherUpper).toLowerCase();
    tmp = tmp_0 === charCodeAt(tmp$ret$5, 0);
  }
  return tmp;
}
function toIntOrNull(_this__u8e3s4) {
  return toIntOrNull_0(_this__u8e3s4, 10);
}
function toIntOrNull_0(_this__u8e3s4, radix) {
  checkRadix(radix);
  var length = _this__u8e3s4.length;
  if (length === 0)
    return null;
  var start;
  var isNegative;
  var limit;
  var firstChar = charCodeAt(_this__u8e3s4, 0);
  if (Char$compareTo_impl_dm7mnv(firstChar, Char$__init__impl__fq95zl(48)) < 0) {
    if (length === 1)
      return null;
    start = 1;
    if (firstChar === Char$__init__impl__fq95zl(45)) {
      isNegative = true;
      limit = -2147483648;
    } else if (firstChar === Char$__init__impl__fq95zl(43)) {
      isNegative = false;
      limit = -2147483647;
    } else
      return null;
  } else {
    start = 0;
    isNegative = false;
    limit = -2147483647;
  }
  var limitForMaxRadix = -59652323;
  var limitBeforeMul = limitForMaxRadix;
  var result = 0;
  var inductionVariable = start;
  if (inductionVariable < length)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      var digit = digitOf(charCodeAt(_this__u8e3s4, i), radix);
      if (digit < 0)
        return null;
      if (result < limitBeforeMul) {
        if (limitBeforeMul === limitForMaxRadix) {
          limitBeforeMul = limit / radix | 0;
          if (result < limitBeforeMul) {
            return null;
          }
        } else {
          return null;
        }
      }
      result = imul_0(result, radix);
      if (result < (limit + digit | 0))
        return null;
      result = result - digit | 0;
    }
     while (inductionVariable < length);
  return isNegative ? result : -result | 0;
}
function numberFormatError(input) {
  throw NumberFormatException$NumberFormatException_init_$Create$_0("Invalid number format: '" + input + "'");
}
function trim(_this__u8e3s4) {
  // Inline function 'kotlin.text.trim' call
  var startIndex = 0;
  var endIndex = charSequenceLength(_this__u8e3s4) - 1 | 0;
  var startFound = false;
  $l$loop: while (startIndex <= endIndex) {
    var index = !startFound ? startIndex : endIndex;
    var p0 = charSequenceGet(_this__u8e3s4, index);
    var match = isWhitespace(p0);
    if (!startFound) {
      if (!match)
        startFound = true;
      else
        startIndex = startIndex + 1 | 0;
    } else {
      if (!match)
        break $l$loop;
      else
        endIndex = endIndex - 1 | 0;
    }
  }
  return charSequenceSubSequence(_this__u8e3s4, startIndex, endIndex + 1 | 0);
}
function indexOf_1(_this__u8e3s4, char, startIndex, ignoreCase) {
  startIndex = startIndex === VOID ? 0 : startIndex;
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  var tmp;
  var tmp_0;
  if (ignoreCase) {
    tmp_0 = true;
  } else {
    tmp_0 = !(typeof _this__u8e3s4 === 'string');
  }
  if (tmp_0) {
    // Inline function 'kotlin.charArrayOf' call
    var tmp$ret$0 = charArrayOf([char]);
    tmp = indexOfAny(_this__u8e3s4, tmp$ret$0, startIndex, ignoreCase);
  } else {
    // Inline function 'kotlin.text.nativeIndexOf' call
    // Inline function 'kotlin.text.nativeIndexOf' call
    var str = toString(char);
    // Inline function 'kotlin.js.asDynamic' call
    tmp = _this__u8e3s4.indexOf(str, startIndex);
  }
  return tmp;
}
function contains_1(_this__u8e3s4, char, ignoreCase) {
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  return indexOf_1(_this__u8e3s4, char, VOID, ignoreCase) >= 0;
}
function split(_this__u8e3s4, delimiters, ignoreCase, limit) {
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  limit = limit === VOID ? 0 : limit;
  if (delimiters.length === 1) {
    return split_0(_this__u8e3s4, toString(delimiters[0]), ignoreCase, limit);
  }
  // Inline function 'kotlin.collections.map' call
  var this_0 = asIterable(rangesDelimitedBy(_this__u8e3s4, delimiters, VOID, ignoreCase, limit));
  // Inline function 'kotlin.collections.mapTo' call
  var destination = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
  var _iterator__ex2g4s = this_0.i();
  while (_iterator__ex2g4s.j()) {
    var item = _iterator__ex2g4s.k();
    var tmp$ret$2 = substring_1(_this__u8e3s4, item);
    destination.h(tmp$ret$2);
  }
  return destination;
}
function isBlank(_this__u8e3s4) {
  var tmp$ret$0;
  $l$block: {
    // Inline function 'kotlin.text.all' call
    var inductionVariable = 0;
    while (inductionVariable < charSequenceLength(_this__u8e3s4)) {
      var element = charSequenceGet(_this__u8e3s4, inductionVariable);
      inductionVariable = inductionVariable + 1 | 0;
      if (!isWhitespace(element)) {
        tmp$ret$0 = false;
        break $l$block;
      }
    }
    tmp$ret$0 = true;
  }
  return tmp$ret$0;
}
function indexOfAny(_this__u8e3s4, chars, startIndex, ignoreCase) {
  startIndex = startIndex === VOID ? 0 : startIndex;
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  var tmp;
  if (!ignoreCase && chars.length === 1) {
    tmp = typeof _this__u8e3s4 === 'string';
  } else {
    tmp = false;
  }
  if (tmp) {
    var char = single(chars);
    // Inline function 'kotlin.text.nativeIndexOf' call
    // Inline function 'kotlin.text.nativeIndexOf' call
    var str = toString(char);
    // Inline function 'kotlin.js.asDynamic' call
    return _this__u8e3s4.indexOf(str, startIndex);
  }
  var inductionVariable = coerceAtLeast(startIndex, 0);
  var last = get_lastIndex_1(_this__u8e3s4);
  if (inductionVariable <= last)
    do {
      var index = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      var charAtIndex = charSequenceGet(_this__u8e3s4, index);
      var tmp$ret$3;
      $l$block: {
        // Inline function 'kotlin.collections.any' call
        var inductionVariable_0 = 0;
        var last_0 = chars.length;
        while (inductionVariable_0 < last_0) {
          var element = chars[inductionVariable_0];
          inductionVariable_0 = inductionVariable_0 + 1 | 0;
          if (equals_0(element, charAtIndex, ignoreCase)) {
            tmp$ret$3 = true;
            break $l$block;
          }
        }
        tmp$ret$3 = false;
      }
      if (tmp$ret$3)
        return index;
    }
     while (!(index === last));
  return -1;
}
function split_0(_this__u8e3s4, delimiter, ignoreCase, limit) {
  requireNonNegativeLimit(limit);
  var currentOffset = 0;
  var nextIndex = indexOf_2(_this__u8e3s4, delimiter, currentOffset, ignoreCase);
  if (nextIndex === -1 || limit === 1) {
    return listOf(toString_1(_this__u8e3s4));
  }
  var isLimited = limit > 0;
  var result = ArrayList$ArrayList_init_$Create$_0(isLimited ? coerceAtMost(limit, 10) : 10);
  $l$loop: do {
    var tmp2 = currentOffset;
    // Inline function 'kotlin.text.substring' call
    var endIndex = nextIndex;
    var tmp$ret$0 = toString_1(charSequenceSubSequence(_this__u8e3s4, tmp2, endIndex));
    result.h(tmp$ret$0);
    currentOffset = nextIndex + delimiter.length | 0;
    if (isLimited && result.l() === (limit - 1 | 0))
      break $l$loop;
    nextIndex = indexOf_2(_this__u8e3s4, delimiter, currentOffset, ignoreCase);
  }
   while (!(nextIndex === -1));
  var tmp2_0 = currentOffset;
  // Inline function 'kotlin.text.substring' call
  var endIndex_0 = charSequenceLength(_this__u8e3s4);
  var tmp$ret$1 = toString_1(charSequenceSubSequence(_this__u8e3s4, tmp2_0, endIndex_0));
  result.h(tmp$ret$1);
  return result;
}
function rangesDelimitedBy(_this__u8e3s4, delimiters, startIndex, ignoreCase, limit) {
  startIndex = startIndex === VOID ? 0 : startIndex;
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  limit = limit === VOID ? 0 : limit;
  requireNonNegativeLimit(limit);
  return new DelimitedRangesSequence(_this__u8e3s4, startIndex, limit, rangesDelimitedBy$lambda(delimiters, ignoreCase));
}
function substring_1(_this__u8e3s4, range) {
  return toString_1(charSequenceSubSequence(_this__u8e3s4, range.m8(), range.n8() + 1 | 0));
}
function get_lastIndex_1(_this__u8e3s4) {
  return charSequenceLength(_this__u8e3s4) - 1 | 0;
}
function requireNonNegativeLimit(limit) {
  // Inline function 'kotlin.require' call
  if (!(limit >= 0)) {
    var message = 'Limit must be non-negative, but was ' + limit;
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
  }
  return Unit$instance;
}
function indexOf_2(_this__u8e3s4, string, startIndex, ignoreCase) {
  startIndex = startIndex === VOID ? 0 : startIndex;
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  var tmp;
  var tmp_0;
  if (ignoreCase) {
    tmp_0 = true;
  } else {
    tmp_0 = !(typeof _this__u8e3s4 === 'string');
  }
  if (tmp_0) {
    tmp = indexOf_3(_this__u8e3s4, string, startIndex, charSequenceLength(_this__u8e3s4), ignoreCase);
  } else {
    // Inline function 'kotlin.text.nativeIndexOf' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp = _this__u8e3s4.indexOf(string, startIndex);
  }
  return tmp;
}
function _no_name_provided_$calcNext_xsrigz_0($this) {
  if ($this.gb_1 < 0) {
    $this.eb_1 = 0;
    $this.hb_1 = null;
  } else {
    var tmp;
    var tmp_0;
    if ($this.jb_1.mb_1 > 0) {
      $this.ib_1 = $this.ib_1 + 1 | 0;
      tmp_0 = $this.ib_1 >= $this.jb_1.mb_1;
    } else {
      tmp_0 = false;
    }
    if (tmp_0) {
      tmp = true;
    } else {
      tmp = $this.gb_1 > charSequenceLength($this.jb_1.kb_1);
    }
    if (tmp) {
      $this.hb_1 = numberRangeToNumber($this.fb_1, get_lastIndex_1($this.jb_1.kb_1));
      $this.gb_1 = -1;
    } else {
      var match = $this.jb_1.nb_1($this.jb_1.kb_1, $this.gb_1);
      if (match == null) {
        $this.hb_1 = numberRangeToNumber($this.fb_1, get_lastIndex_1($this.jb_1.kb_1));
        $this.gb_1 = -1;
      } else {
        var index = match.ba();
        var length = match.ca();
        $this.hb_1 = until($this.fb_1, index);
        $this.fb_1 = index + length | 0;
        $this.gb_1 = $this.fb_1 + (length === 0 ? 1 : 0) | 0;
      }
    }
    $this.eb_1 = 1;
  }
}
function DelimitedRangesSequence$iterator$1(this$0) {
  this.jb_1 = this$0;
  this.eb_1 = -1;
  this.fb_1 = coerceIn(this$0.lb_1, 0, charSequenceLength(this$0.kb_1));
  this.gb_1 = this.fb_1;
  this.hb_1 = null;
  this.ib_1 = 0;
}
protoOf(DelimitedRangesSequence$iterator$1).k = function () {
  if (this.eb_1 === -1) {
    _no_name_provided_$calcNext_xsrigz_0(this);
  }
  if (this.eb_1 === 0)
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  var tmp = ensureNotNull(this.hb_1);
  var result = tmp instanceof IntRange ? tmp : THROW_CCE();
  this.hb_1 = null;
  this.eb_1 = -1;
  return result;
};
protoOf(DelimitedRangesSequence$iterator$1).j = function () {
  if (this.eb_1 === -1) {
    _no_name_provided_$calcNext_xsrigz_0(this);
  }
  return this.eb_1 === 1;
};
function DelimitedRangesSequence(input, startIndex, limit, getNextMatch) {
  this.kb_1 = input;
  this.lb_1 = startIndex;
  this.mb_1 = limit;
  this.nb_1 = getNextMatch;
}
protoOf(DelimitedRangesSequence).i = function () {
  return new DelimitedRangesSequence$iterator$1(this);
};
function indexOf_3(_this__u8e3s4, other, startIndex, endIndex, ignoreCase, last) {
  last = last === VOID ? false : last;
  var indices = !last ? numberRangeToNumber(coerceAtLeast(startIndex, 0), coerceAtMost(endIndex, charSequenceLength(_this__u8e3s4))) : downTo(coerceAtMost(startIndex, get_lastIndex_1(_this__u8e3s4)), coerceAtLeast(endIndex, 0));
  var tmp;
  if (typeof _this__u8e3s4 === 'string') {
    tmp = typeof other === 'string';
  } else {
    tmp = false;
  }
  if (tmp) {
    var inductionVariable = indices.xa_1;
    var last_0 = indices.ya_1;
    var step = indices.za_1;
    if (step > 0 && inductionVariable <= last_0 || (step < 0 && last_0 <= inductionVariable))
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + step | 0;
        if (regionMatches(other, 0, _this__u8e3s4, index, other.length, ignoreCase))
          return index;
      }
       while (!(index === last_0));
  } else {
    var inductionVariable_0 = indices.xa_1;
    var last_1 = indices.ya_1;
    var step_0 = indices.za_1;
    if (step_0 > 0 && inductionVariable_0 <= last_1 || (step_0 < 0 && last_1 <= inductionVariable_0))
      do {
        var index_0 = inductionVariable_0;
        inductionVariable_0 = inductionVariable_0 + step_0 | 0;
        if (regionMatchesImpl(other, 0, _this__u8e3s4, index_0, charSequenceLength(other), ignoreCase))
          return index_0;
      }
       while (!(index_0 === last_1));
  }
  return -1;
}
function regionMatchesImpl(_this__u8e3s4, thisOffset, other, otherOffset, length, ignoreCase) {
  if (otherOffset < 0 || thisOffset < 0 || thisOffset > (charSequenceLength(_this__u8e3s4) - length | 0) || otherOffset > (charSequenceLength(other) - length | 0)) {
    return false;
  }
  var inductionVariable = 0;
  if (inductionVariable < length)
    do {
      var index = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      if (!equals_0(charSequenceGet(_this__u8e3s4, thisOffset + index | 0), charSequenceGet(other, otherOffset + index | 0), ignoreCase))
        return false;
    }
     while (inductionVariable < length);
  return true;
}
function startsWith_0(_this__u8e3s4, char, ignoreCase) {
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  return charSequenceLength(_this__u8e3s4) > 0 && equals_0(charSequenceGet(_this__u8e3s4, 0), char, ignoreCase);
}
function endsWith(_this__u8e3s4, char, ignoreCase) {
  ignoreCase = ignoreCase === VOID ? false : ignoreCase;
  return charSequenceLength(_this__u8e3s4) > 0 && equals_0(charSequenceGet(_this__u8e3s4, get_lastIndex_1(_this__u8e3s4)), char, ignoreCase);
}
function trimEnd(_this__u8e3s4, chars) {
  // Inline function 'kotlin.text.trimEnd' call
  var tmp0 = isCharSequence(_this__u8e3s4) ? _this__u8e3s4 : THROW_CCE();
  var tmp$ret$1;
  $l$block: {
    // Inline function 'kotlin.text.trimEnd' call
    var inductionVariable = charSequenceLength(tmp0) - 1 | 0;
    if (0 <= inductionVariable)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + -1 | 0;
        var it = charSequenceGet(tmp0, index);
        if (!contains_0(chars, it)) {
          tmp$ret$1 = charSequenceSubSequence(tmp0, 0, index + 1 | 0);
          break $l$block;
        }
      }
       while (0 <= inductionVariable);
    tmp$ret$1 = '';
  }
  return toString_1(tmp$ret$1);
}
function trimStart(_this__u8e3s4, chars) {
  // Inline function 'kotlin.text.trimStart' call
  var tmp0 = isCharSequence(_this__u8e3s4) ? _this__u8e3s4 : THROW_CCE();
  var tmp$ret$1;
  $l$block: {
    // Inline function 'kotlin.text.trimStart' call
    var inductionVariable = 0;
    var last = charSequenceLength(tmp0) - 1 | 0;
    if (inductionVariable <= last)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var it = charSequenceGet(tmp0, index);
        if (!contains_0(chars, it)) {
          tmp$ret$1 = charSequenceSubSequence(tmp0, index, charSequenceLength(tmp0));
          break $l$block;
        }
      }
       while (inductionVariable <= last);
    tmp$ret$1 = '';
  }
  return toString_1(tmp$ret$1);
}
function rangesDelimitedBy$lambda($delimiters, $ignoreCase) {
  return function ($this$DelimitedRangesSequence, currentIndex) {
    // Inline function 'kotlin.let' call
    var it = indexOfAny($this$DelimitedRangesSequence, $delimiters, currentIndex, $ignoreCase);
    return it < 0 ? null : to(it, 1);
  };
}
function MatchNamedGroupCollection() {
}
function UnsafeLazyImpl(initializer) {
  this.ob_1 = initializer;
  this.pb_1 = UNINITIALIZED_VALUE$instance;
}
protoOf(UnsafeLazyImpl).m1 = function () {
  if (this.pb_1 === UNINITIALIZED_VALUE$instance) {
    this.pb_1 = ensureNotNull(this.ob_1)();
    this.ob_1 = null;
  }
  return this.pb_1;
};
protoOf(UnsafeLazyImpl).qb = function () {
  return !(this.pb_1 === UNINITIALIZED_VALUE$instance);
};
protoOf(UnsafeLazyImpl).toString = function () {
  return this.qb() ? toString_0(this.m1()) : 'Lazy value not initialized yet.';
};
var UNINITIALIZED_VALUE$instance;
function UNINITIALIZED_VALUE() {
}
function Pair(first, second) {
  this.z9_1 = first;
  this.aa_1 = second;
}
protoOf(Pair).toString = function () {
  return '(' + toString_0(this.z9_1) + ', ' + toString_0(this.aa_1) + ')';
};
protoOf(Pair).ba = function () {
  return this.z9_1;
};
protoOf(Pair).ca = function () {
  return this.aa_1;
};
protoOf(Pair).hashCode = function () {
  var result = this.z9_1 == null ? 0 : hashCode_0(this.z9_1);
  result = imul_0(result, 31) + (this.aa_1 == null ? 0 : hashCode_0(this.aa_1)) | 0;
  return result;
};
protoOf(Pair).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Pair))
    return false;
  if (!equals(this.z9_1, other.z9_1))
    return false;
  if (!equals(this.aa_1, other.aa_1))
    return false;
  return true;
};
function to(_this__u8e3s4, that) {
  return new Pair(_this__u8e3s4, that);
}
function Span(start, end) {
  this.rb_1 = start;
  this.sb_1 = end;
}
protoOf(Span).toString = function () {
  return 'Span(' + 'start=' + this.rb_1 + ', ' + 'end=' + this.sb_1 + ')';
};
protoOf(Span).hashCode = function () {
  var result = this.rb_1;
  result = imul_0(result, 31) + this.sb_1 | 0;
  return result;
};
protoOf(Span).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Span))
    return false;
  if (!(this.rb_1 === other.rb_1))
    return false;
  if (!(this.sb_1 === other.sb_1))
    return false;
  return true;
};
var Op$Companion$instance;
function Op$Companion$getInstance() {
  Op$static_init();
  return Op$Companion$instance;
}
var Op$static_init_state;
function Op$static_init() {
  var state = Op$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(Op);
  }
  Op$static_init_state = 0;
  try {
    Op$EQ$instance = new Op('EQ', 0, ':');
    Op$EXACT$instance = new Op('EXACT', 1, '=');
    Op$NEQ$instance = new Op('NEQ', 2, '!=');
    Op$LE$instance = new Op('LE', 3, '<=');
    Op$GE$instance = new Op('GE', 4, '>=');
    Op$LT$instance = new Op('LT', 5, '<');
    Op$GT$instance = new Op('GT', 6, '>');
    if (Op$Companion$instance == null)
      new Op$Companion();
  } catch ($p) {
    var reason = $p;
    Op$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
var Op$EQ$instance;
var Op$EXACT$instance;
var Op$NEQ$instance;
var Op$LE$instance;
var Op$GE$instance;
var Op$LT$instance;
var Op$GT$instance;
function Op$Companion() {
  Op$Companion$instance = this;
  this.tb_1 = listOf_0([Op$LE$getInstance(), Op$GE$getInstance(), Op$NEQ$getInstance(), Op$EQ$getInstance(), Op$EXACT$getInstance(), Op$LT$getInstance(), Op$GT$getInstance()]);
}
function Op$EQ$getInstance() {
  Op$static_init();
  return Op$EQ$instance;
}
function Op$EXACT$getInstance() {
  Op$static_init();
  return Op$EXACT$instance;
}
function Op$NEQ$getInstance() {
  Op$static_init();
  return Op$NEQ$instance;
}
function Op$LE$getInstance() {
  Op$static_init();
  return Op$LE$instance;
}
function Op$GE$getInstance() {
  Op$static_init();
  return Op$GE$instance;
}
function Op$LT$getInstance() {
  Op$static_init();
  return Op$LT$instance;
}
function Op$GT$getInstance() {
  Op$static_init();
  return Op$GT$instance;
}
function Op(name, ordinal, text) {
  Enum.call(this, name, ordinal);
  this.wb_1 = text;
}
var TokenKind$LParen$instance;
var TokenKind$RParen$instance;
var TokenKind$Or$instance;
var TokenKind$And$instance;
var TokenKind$Not$instance;
var TokenKind$Term$instance;
function TokenKind$LParen() {
}
function TokenKind$RParen() {
}
function TokenKind$Or() {
}
function TokenKind$And() {
}
function TokenKind$Not() {
}
function TokenKind$Term() {
}
function Token(kind, span, negate, key, op, value, regex, regexFlags, exact, keySpan) {
  negate = negate === VOID ? false : negate;
  key = key === VOID ? null : key;
  op = op === VOID ? Op$EQ$getInstance() : op;
  value = value === VOID ? '' : value;
  regex = regex === VOID ? false : regex;
  regexFlags = regexFlags === VOID ? '' : regexFlags;
  exact = exact === VOID ? false : exact;
  keySpan = keySpan === VOID ? null : keySpan;
  this.xb_1 = kind;
  this.yb_1 = span;
  this.zb_1 = negate;
  this.ac_1 = key;
  this.bc_1 = op;
  this.cc_1 = value;
  this.dc_1 = regex;
  this.ec_1 = regexFlags;
  this.fc_1 = exact;
  this.gc_1 = keySpan;
}
protoOf(Token).toString = function () {
  return 'Token(' + 'kind=' + toString_1(this.xb_1) + ', ' + 'span=' + this.yb_1.toString() + ', ' + 'negate=' + this.zb_1 + ', ' + 'key=' + this.ac_1 + ', ' + 'op=' + this.bc_1.toString() + ', ' + 'value=' + this.cc_1 + ', ' + 'regex=' + this.dc_1 + ', ' + 'regexFlags=' + this.ec_1 + ', ' + 'exact=' + this.fc_1 + ', ' + 'keySpan=' + toString_0(this.gc_1) + ')';
};
protoOf(Token).hashCode = function () {
  var result = hashCode_0(this.xb_1);
  result = imul_0(result, 31) + this.yb_1.hashCode() | 0;
  result = imul_0(result, 31) + getBooleanHashCode(this.zb_1) | 0;
  result = imul_0(result, 31) + (this.ac_1 == null ? 0 : getStringHashCode(this.ac_1)) | 0;
  result = imul_0(result, 31) + this.bc_1.hashCode() | 0;
  result = imul_0(result, 31) + getStringHashCode(this.cc_1) | 0;
  result = imul_0(result, 31) + getBooleanHashCode(this.dc_1) | 0;
  result = imul_0(result, 31) + getStringHashCode(this.ec_1) | 0;
  result = imul_0(result, 31) + getBooleanHashCode(this.fc_1) | 0;
  result = imul_0(result, 31) + (this.gc_1 == null ? 0 : this.gc_1.hashCode()) | 0;
  return result;
};
protoOf(Token).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Token))
    return false;
  if (!equals(this.xb_1, other.xb_1))
    return false;
  if (!this.yb_1.equals(other.yb_1))
    return false;
  if (!(this.zb_1 === other.zb_1))
    return false;
  if (!(this.ac_1 == other.ac_1))
    return false;
  if (!this.bc_1.equals(other.bc_1))
    return false;
  if (!(this.cc_1 === other.cc_1))
    return false;
  if (!(this.dc_1 === other.dc_1))
    return false;
  if (!(this.ec_1 === other.ec_1))
    return false;
  if (!(this.fc_1 === other.fc_1))
    return false;
  if (!equals(this.gc_1, other.gc_1))
    return false;
  return true;
};
function AndNode(children, span) {
  this.hc_1 = children;
  this.ic_1 = span;
}
protoOf(AndNode).jc = function () {
  return this.ic_1;
};
protoOf(AndNode).kc = function (children, span) {
  return new AndNode(children, span);
};
protoOf(AndNode).lc = function (children, span, $super) {
  children = children === VOID ? this.hc_1 : children;
  span = span === VOID ? this.ic_1 : span;
  return $super === VOID ? this.kc(children, span) : $super.kc.call(this, children, span);
};
protoOf(AndNode).toString = function () {
  return 'AndNode(' + 'children=' + toString_1(this.hc_1) + ', ' + 'span=' + this.ic_1.toString() + ')';
};
protoOf(AndNode).hashCode = function () {
  var result = hashCode_0(this.hc_1);
  result = imul_0(result, 31) + this.ic_1.hashCode() | 0;
  return result;
};
protoOf(AndNode).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof AndNode))
    return false;
  if (!equals(this.hc_1, other.hc_1))
    return false;
  if (!this.ic_1.equals(other.ic_1))
    return false;
  return true;
};
function OrNode(children, span) {
  this.mc_1 = children;
  this.nc_1 = span;
}
protoOf(OrNode).jc = function () {
  return this.nc_1;
};
protoOf(OrNode).kc = function (children, span) {
  return new OrNode(children, span);
};
protoOf(OrNode).oc = function (children, span, $super) {
  children = children === VOID ? this.mc_1 : children;
  span = span === VOID ? this.nc_1 : span;
  return $super === VOID ? this.kc(children, span) : $super.kc.call(this, children, span);
};
protoOf(OrNode).toString = function () {
  return 'OrNode(' + 'children=' + toString_1(this.mc_1) + ', ' + 'span=' + this.nc_1.toString() + ')';
};
protoOf(OrNode).hashCode = function () {
  var result = hashCode_0(this.mc_1);
  result = imul_0(result, 31) + this.nc_1.hashCode() | 0;
  return result;
};
protoOf(OrNode).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof OrNode))
    return false;
  if (!equals(this.mc_1, other.mc_1))
    return false;
  if (!this.nc_1.equals(other.nc_1))
    return false;
  return true;
};
function NotNode(child, span) {
  this.pc_1 = child;
  this.qc_1 = span;
}
protoOf(NotNode).jc = function () {
  return this.qc_1;
};
protoOf(NotNode).rc = function (child, span) {
  return new NotNode(child, span);
};
protoOf(NotNode).sc = function (child, span, $super) {
  child = child === VOID ? this.pc_1 : child;
  span = span === VOID ? this.qc_1 : span;
  return $super === VOID ? this.rc(child, span) : $super.rc.call(this, child, span);
};
protoOf(NotNode).toString = function () {
  return 'NotNode(' + 'child=' + toString_1(this.pc_1) + ', ' + 'span=' + this.qc_1.toString() + ')';
};
protoOf(NotNode).hashCode = function () {
  var result = hashCode_0(this.pc_1);
  result = imul_0(result, 31) + this.qc_1.hashCode() | 0;
  return result;
};
protoOf(NotNode).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof NotNode))
    return false;
  if (!equals(this.pc_1, other.pc_1))
    return false;
  if (!this.qc_1.equals(other.qc_1))
    return false;
  return true;
};
function AtomNode(key, op, value, regex, regexFlags, exact, span, keySpan) {
  keySpan = keySpan === VOID ? null : keySpan;
  this.tc_1 = key;
  this.uc_1 = op;
  this.vc_1 = value;
  this.wc_1 = regex;
  this.xc_1 = regexFlags;
  this.yc_1 = exact;
  this.zc_1 = span;
  this.ad_1 = keySpan;
}
protoOf(AtomNode).jc = function () {
  return this.zc_1;
};
protoOf(AtomNode).bd = function (key, op, value, regex, regexFlags, exact, span, keySpan) {
  return new AtomNode(key, op, value, regex, regexFlags, exact, span, keySpan);
};
protoOf(AtomNode).cd = function (key, op, value, regex, regexFlags, exact, span, keySpan, $super) {
  key = key === VOID ? this.tc_1 : key;
  op = op === VOID ? this.uc_1 : op;
  value = value === VOID ? this.vc_1 : value;
  regex = regex === VOID ? this.wc_1 : regex;
  regexFlags = regexFlags === VOID ? this.xc_1 : regexFlags;
  exact = exact === VOID ? this.yc_1 : exact;
  span = span === VOID ? this.zc_1 : span;
  keySpan = keySpan === VOID ? this.ad_1 : keySpan;
  return $super === VOID ? this.bd(key, op, value, regex, regexFlags, exact, span, keySpan) : $super.bd.call(this, key, op, value, regex, regexFlags, exact, span, keySpan);
};
protoOf(AtomNode).toString = function () {
  return 'AtomNode(' + 'key=' + this.tc_1 + ', ' + 'op=' + this.uc_1.toString() + ', ' + 'value=' + this.vc_1 + ', ' + 'regex=' + this.wc_1 + ', ' + 'regexFlags=' + this.xc_1 + ', ' + 'exact=' + this.yc_1 + ', ' + 'span=' + this.zc_1.toString() + ', ' + 'keySpan=' + toString_0(this.ad_1) + ')';
};
protoOf(AtomNode).hashCode = function () {
  var result = this.tc_1 == null ? 0 : getStringHashCode(this.tc_1);
  result = imul_0(result, 31) + this.uc_1.hashCode() | 0;
  result = imul_0(result, 31) + getStringHashCode(this.vc_1) | 0;
  result = imul_0(result, 31) + getBooleanHashCode(this.wc_1) | 0;
  result = imul_0(result, 31) + getStringHashCode(this.xc_1) | 0;
  result = imul_0(result, 31) + getBooleanHashCode(this.yc_1) | 0;
  result = imul_0(result, 31) + this.zc_1.hashCode() | 0;
  result = imul_0(result, 31) + (this.ad_1 == null ? 0 : this.ad_1.hashCode()) | 0;
  return result;
};
protoOf(AtomNode).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof AtomNode))
    return false;
  if (!(this.tc_1 == other.tc_1))
    return false;
  if (!this.uc_1.equals(other.uc_1))
    return false;
  if (!(this.vc_1 === other.vc_1))
    return false;
  if (!(this.wc_1 === other.wc_1))
    return false;
  if (!(this.xc_1 === other.xc_1))
    return false;
  if (!(this.yc_1 === other.yc_1))
    return false;
  if (!this.zc_1.equals(other.zc_1))
    return false;
  if (!equals(this.ad_1, other.ad_1))
    return false;
  return true;
};
function ParseError(message, span, suggestion, fix) {
  suggestion = suggestion === VOID ? null : suggestion;
  fix = fix === VOID ? null : fix;
  this.dd_1 = message;
  this.ed_1 = span;
  this.fd_1 = suggestion;
  this.gd_1 = fix;
}
protoOf(ParseError).toString = function () {
  return 'ParseError(' + 'message=' + this.dd_1 + ', ' + 'span=' + this.ed_1.toString() + ', ' + 'suggestion=' + this.fd_1 + ', ' + 'fix=' + toString_0(this.gd_1) + ')';
};
protoOf(ParseError).hashCode = function () {
  var result = getStringHashCode(this.dd_1);
  result = imul_0(result, 31) + this.ed_1.hashCode() | 0;
  result = imul_0(result, 31) + (this.fd_1 == null ? 0 : getStringHashCode(this.fd_1)) | 0;
  result = imul_0(result, 31) + (this.gd_1 == null ? 0 : this.gd_1.hashCode()) | 0;
  return result;
};
protoOf(ParseError).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof ParseError))
    return false;
  if (!(this.dd_1 === other.dd_1))
    return false;
  if (!this.ed_1.equals(other.ed_1))
    return false;
  if (!(this.fd_1 == other.fd_1))
    return false;
  if (!equals(this.gd_1, other.gd_1))
    return false;
  return true;
};
function Fix(span, text) {
  this.hd_1 = span;
  this.id_1 = text;
}
protoOf(Fix).toString = function () {
  return 'Fix(' + 'span=' + this.hd_1.toString() + ', ' + 'text=' + this.id_1 + ')';
};
protoOf(Fix).hashCode = function () {
  var result = this.hd_1.hashCode();
  result = imul_0(result, 31) + getStringHashCode(this.id_1) | 0;
  return result;
};
protoOf(Fix).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Fix))
    return false;
  if (!this.hd_1.equals(other.hd_1))
    return false;
  if (!(this.id_1 === other.id_1))
    return false;
  return true;
};
var ColorSugar$ColorParse$Colorless$instance;
var ColorSugar$ColorParse$Multi$instance;
var ColorSugar$ColorParse$Mono$instance;
function ColorSugar$ColorParse$Colorless() {
}
function ColorSugar$ColorParse$Multi() {
}
function ColorSugar$ColorParse$Mono() {
}
function ColorSugar$ColorParse$Colors(set) {
  this.jd_1 = set;
}
protoOf(ColorSugar$ColorParse$Colors).toString = function () {
  return 'Colors(' + 'set=' + toString_1(this.jd_1) + ')';
};
protoOf(ColorSugar$ColorParse$Colors).hashCode = function () {
  return hashCode_0(this.jd_1);
};
protoOf(ColorSugar$ColorParse$Colors).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof ColorSugar$ColorParse$Colors))
    return false;
  if (!equals(this.jd_1, other.jd_1))
    return false;
  return true;
};
function ColorSugar$ColorParse$Count(value) {
  this.kd_1 = value;
}
protoOf(ColorSugar$ColorParse$Count).toString = function () {
  return 'Count(' + 'value=' + this.kd_1 + ')';
};
protoOf(ColorSugar$ColorParse$Count).hashCode = function () {
  return this.kd_1;
};
protoOf(ColorSugar$ColorParse$Count).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof ColorSugar$ColorParse$Count))
    return false;
  if (!(this.kd_1 === other.kd_1))
    return false;
  return true;
};
function ColorSugar$ColorParse$Error(message) {
  this.ld_1 = message;
}
protoOf(ColorSugar$ColorParse$Error).toString = function () {
  return 'Error(' + 'message=' + this.ld_1 + ')';
};
protoOf(ColorSugar$ColorParse$Error).hashCode = function () {
  return getStringHashCode(this.ld_1);
};
protoOf(ColorSugar$ColorParse$Error).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof ColorSugar$ColorParse$Error))
    return false;
  if (!(this.ld_1 === other.ld_1))
    return false;
  return true;
};
var ColorSugar$instance;
function ColorSugar$getInstance() {
  if (ColorSugar$instance == null)
    new ColorSugar();
  return ColorSugar$instance;
}
function ColorSugar() {
  ColorSugar$instance = this;
  this.md_1 = mapOf([to(new Char(Char$__init__impl__fq95zl(119)), 'WHITE'), to(new Char(Char$__init__impl__fq95zl(117)), 'BLUE'), to(new Char(Char$__init__impl__fq95zl(98)), 'BLACK'), to(new Char(Char$__init__impl__fq95zl(114)), 'RED'), to(new Char(Char$__init__impl__fq95zl(103)), 'GREEN')]);
  this.nd_1 = mapOf([to('white', 'WHITE'), to('blue', 'BLUE'), to('black', 'BLACK'), to('red', 'RED'), to('green', 'GREEN')]);
  this.od_1 = mapOf([to('azorius', listOf_0(['WHITE', 'BLUE'])), to('dimir', listOf_0(['BLUE', 'BLACK'])), to('rakdos', listOf_0(['BLACK', 'RED'])), to('gruul', listOf_0(['RED', 'GREEN'])), to('selesnya', listOf_0(['GREEN', 'WHITE'])), to('orzhov', listOf_0(['WHITE', 'BLACK'])), to('izzet', listOf_0(['BLUE', 'RED'])), to('golgari', listOf_0(['BLACK', 'GREEN'])), to('boros', listOf_0(['RED', 'WHITE'])), to('simic', listOf_0(['GREEN', 'BLUE'])), to('bant', listOf_0(['GREEN', 'WHITE', 'BLUE'])), to('esper', listOf_0(['WHITE', 'BLUE', 'BLACK'])), to('grixis', listOf_0(['BLUE', 'BLACK', 'RED'])), to('jund', listOf_0(['BLACK', 'RED', 'GREEN'])), to('naya', listOf_0(['RED', 'GREEN', 'WHITE'])), to('abzan', listOf_0(['WHITE', 'BLACK', 'GREEN'])), to('jeskai', listOf_0(['BLUE', 'RED', 'WHITE'])), to('sultai', listOf_0(['BLACK', 'GREEN', 'BLUE'])), to('mardu', listOf_0(['RED', 'WHITE', 'BLACK'])), to('temur', listOf_0(['GREEN', 'BLUE', 'RED'])), to('yore-tiller', listOf_0(['WHITE', 'BLUE', 'BLACK', 'RED'])), to('glint-eye', listOf_0(['BLUE', 'BLACK', 'RED', 'GREEN'])), to('dune-brood', listOf_0(['BLACK', 'RED', 'GREEN', 'WHITE'])), to('ink-treader', listOf_0(['RED', 'GREEN', 'WHITE', 'BLUE'])), to('witch-maw', listOf_0(['GREEN', 'WHITE', 'BLUE', 'BLACK'])), to('wubrg', listOf_0(['WHITE', 'BLUE', 'BLACK', 'RED', 'GREEN'])), to('fivecolor', listOf_0(['WHITE', 'BLUE', 'BLACK', 'RED', 'GREEN']))]);
}
protoOf(ColorSugar).pd = function (raw) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  // Inline function 'kotlin.text.trim' call
  var this_0 = raw.toLowerCase();
  var v = toString_1(trim(isCharSequence(this_0) ? this_0 : THROW_CCE()));
  // Inline function 'kotlin.text.isEmpty' call
  if (charSequenceLength(v) === 0)
    return new ColorSugar$ColorParse$Error('Empty color value.');
  var tmp0_safe_receiver = toIntOrNull(v);
  if (tmp0_safe_receiver == null)
    null;
  else {
    // Inline function 'kotlin.let' call
    return new ColorSugar$ColorParse$Count(tmp0_safe_receiver);
  }
  if (v === 'c' || v === 'colorless')
    return ColorSugar$ColorParse$Colorless$instance;
  switch (v) {
    case 'm':
    case 'multi':
    case 'multicolor':
    case 'multicolour':
      return ColorSugar$ColorParse$Multi$instance;
  }
  switch (v) {
    case 'mono':
    case 'monocolor':
    case 'monocolour':
      return ColorSugar$ColorParse$Mono$instance;
  }
  var tmp1_safe_receiver = this.nd_1.p1(v);
  if (tmp1_safe_receiver == null)
    null;
  else {
    // Inline function 'kotlin.let' call
    return new ColorSugar$ColorParse$Colors(setOf(tmp1_safe_receiver));
  }
  var tmp2_safe_receiver = this.od_1.p1(v);
  if (tmp2_safe_receiver == null)
    null;
  else {
    // Inline function 'kotlin.let' call
    return new ColorSugar$ColorParse$Colors(toSet(tmp2_safe_receiver));
  }
  var set = HashSet$HashSet_init_$Create$();
  var inductionVariable = 0;
  var last = v.length;
  while (inductionVariable < last) {
    var ch = charCodeAt(v, inductionVariable);
    inductionVariable = inductionVariable + 1 | 0;
    var tmp3_elvis_lhs = this.md_1.p1(new Char(ch));
    var tmp;
    if (tmp3_elvis_lhs == null) {
      return new ColorSugar$ColorParse$Error('Unknown color "' + toString(ch) + '". Use w/u/b/r/g, a guild/shard/wedge name, or a number.');
    } else {
      tmp = tmp3_elvis_lhs;
    }
    var color = tmp;
    // Inline function 'kotlin.collections.plusAssign' call
    set.h(color);
  }
  return new ColorSugar$ColorParse$Colors(set);
};
var Evaluator$instance;
function Evaluator$getInstance() {
  if (Evaluator$instance == null)
    new Evaluator();
  return Evaluator$instance;
}
function Evaluator$CompileResult(predicate, errors) {
  this.qd_1 = predicate;
  this.rd_1 = errors;
}
protoOf(Evaluator$CompileResult).toString = function () {
  return 'CompileResult(' + 'predicate=' + toString_1(this.qd_1) + ', ' + 'errors=' + toString_1(this.rd_1) + ')';
};
protoOf(Evaluator$CompileResult).hashCode = function () {
  var result = hashCode_0(this.qd_1);
  result = imul_0(result, 31) + hashCode_0(this.rd_1) | 0;
  return result;
};
protoOf(Evaluator$CompileResult).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Evaluator$CompileResult))
    return false;
  if (!equals(this.qd_1, other.qd_1))
    return false;
  if (!equals(this.rd_1, other.rd_1))
    return false;
  return true;
};
function Evaluator$walk($this, node, errors) {
  var tmp;
  if (node instanceof AndNode) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = node.hc_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.i();
    while (_iterator__ex2g4s.j()) {
      var item = _iterator__ex2g4s.k();
      var tmp$ret$2 = Evaluator$walk(Evaluator$getInstance(), item, errors);
      destination.h(tmp$ret$2);
    }
    tmp = Evaluator$andOf($this, destination);
  } else {
    if (node instanceof OrNode) {
      // Inline function 'kotlin.collections.map' call
      var this_1 = node.mc_1;
      // Inline function 'kotlin.collections.mapTo' call
      var destination_0 = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_1, 10));
      var _iterator__ex2g4s_0 = this_1.i();
      while (_iterator__ex2g4s_0.j()) {
        var item_0 = _iterator__ex2g4s_0.k();
        var tmp$ret$5 = Evaluator$walk(Evaluator$getInstance(), item_0, errors);
        destination_0.h(tmp$ret$5);
      }
      tmp = Evaluator$orOf($this, destination_0);
    } else {
      if (node instanceof NotNode) {
        tmp = Evaluator$notOf($this, Evaluator$walk($this, node.pc_1, errors));
      } else {
        if (node instanceof AtomNode) {
          tmp = Evaluator$compileAtom($this, node, errors);
        } else {
          throwNoWhenBranchMatchedException(node);
        }
      }
    }
  }
  return tmp;
}
function Evaluator$andOf($this, ps) {
  // Inline function 'kotlin.collections.toTypedArray' call
  var all = copyToArray(ps);
  return Evaluator$Evaluator$andOf$lambda(all);
}
function Evaluator$orOf($this, ps) {
  // Inline function 'kotlin.collections.toTypedArray' call
  var any = copyToArray(ps);
  return Evaluator$Evaluator$orOf$lambda(any);
}
function Evaluator$notOf($this, p) {
  return Evaluator$Evaluator$notOf$lambda(p);
}
function Evaluator$compileAtom($this, atom, errors) {
  if (atom.tc_1 == null) {
    var matcher = ensureNotNull(Matchers$getInstance().pe_1.p1('name'));
    return Evaluator$runMatcher($this, matcher, atom, errors);
  }
  var matcher_0 = Matchers$getInstance().pe_1.p1(atom.tc_1);
  if (matcher_0 == null) {
    var sugg = Matchers$getInstance().re(atom.tc_1);
    // Inline function 'kotlin.collections.plusAssign' call
    var element = new ParseError('Unknown filter "' + atom.tc_1 + '".', atom.zc_1, !(sugg == null) ? 'Did you mean "' + sugg + ':"?' : null, !(sugg == null) && !(atom.ad_1 == null) ? new Fix(atom.ad_1, sugg) : null);
    errors.h(element);
    return $this.te_1;
  }
  if (!matcher_0.ue().j1(atom.uc_1)) {
    var tmp = 'Operator "' + atom.uc_1.wb_1 + '" is not supported on "' + atom.tc_1 + '". ';
    var tmp_0 = matcher_0.ue();
    // Inline function 'kotlin.collections.plusAssign' call
    var element_0 = new ParseError(tmp + ('Try ' + joinToString_0(tmp_0, ', ', VOID, VOID, VOID, VOID, Evaluator$Evaluator$compileAtom$lambda) + '.'), atom.zc_1);
    errors.h(element_0);
    return $this.te_1;
  }
  return Evaluator$runMatcher($this, matcher_0, atom, errors);
}
function Evaluator$runMatcher($this, matcher, atom, errors) {
  var r = matcher.ve(atom);
  var tmp;
  if (r instanceof MatcherResult$Ok) {
    tmp = r.ye_1;
  } else {
    if (r instanceof MatcherResult$Err) {
      // Inline function 'kotlin.collections.plusAssign' call
      var element = new ParseError(r.we_1, atom.zc_1, r.xe_1);
      errors.h(element);
      tmp = $this.te_1;
    } else {
      throwNoWhenBranchMatchedException(r);
    }
  }
  return tmp;
}
function Evaluator$Evaluator$TRUE$lambda(it) {
  return true;
}
function Evaluator$Evaluator$FALSE$lambda(it) {
  return false;
}
function Evaluator$Evaluator$andOf$lambda($all) {
  return function (c) {
    var ok = true;
    var indexedObject = $all;
    var inductionVariable = 0;
    var last = indexedObject.length;
    $l$loop: while (inductionVariable < last) {
      var p = indexedObject[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      if (!p(c)) {
        ok = false;
        break $l$loop;
      }
    }
    return ok;
  };
}
function Evaluator$Evaluator$orOf$lambda($any) {
  return function (c) {
    var ok = false;
    var indexedObject = $any;
    var inductionVariable = 0;
    var last = indexedObject.length;
    $l$loop: while (inductionVariable < last) {
      var p = indexedObject[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      if (p(c)) {
        ok = true;
        break $l$loop;
      }
    }
    return ok;
  };
}
function Evaluator$Evaluator$notOf$lambda($p) {
  return function (c) {
    return !$p(c);
  };
}
function Evaluator$Evaluator$compileAtom$lambda(it) {
  return '"' + it.wb_1 + '"';
}
function Evaluator() {
  Evaluator$instance = this;
  this.se_1 = Evaluator$Evaluator$TRUE$lambda;
  this.te_1 = Evaluator$Evaluator$FALSE$lambda;
}
protoOf(Evaluator).ze = function (ast) {
  var errors = ArrayList$ArrayList_init_$Create$();
  if (ast == null)
    return new Evaluator$CompileResult(this.se_1, errors);
  var predicate = Evaluator$walk(this, ast, errors);
  return new Evaluator$CompileResult(predicate, errors);
};
var Lexer$instance;
function Lexer$getInstance() {
  if (Lexer$instance == null)
    new Lexer();
  return Lexer$instance;
}
function Lexer$buildTerm($this, raw, span) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var lc = raw.toLowerCase();
  var tmp;
  var tmp_0;
  // Inline function 'kotlin.text.isNotEmpty' call
  if (charSequenceLength(raw) > 0) {
    tmp_0 = !(charCodeAt(raw, 0) === Char$__init__impl__fq95zl(45));
  } else {
    tmp_0 = false;
  }
  if (tmp_0) {
    tmp = !(charCodeAt(raw, 0) === Char$__init__impl__fq95zl(33));
  } else {
    tmp = false;
  }
  if (tmp) {
    switch (lc) {
      case 'and':
        return new Token(TokenKind$And$instance, span);
      case 'or':
        return new Token(TokenKind$Or$instance, span);
      case 'not':
        return new Token(TokenKind$Not$instance, span);
    }
  }
  var term = raw;
  var negate = false;
  var exact = false;
  if (startsWith(term, '-') && term.length > 1) {
    negate = true;
    term = substring(term, 1);
  }
  if (startsWith(term, '!') && term.length > 1) {
    exact = true;
    term = substring(term, 1);
  }
  var match = Lexer$findKeyOp($this, term);
  if (!(match == null)) {
    var key = match.ba();
    var op = match.ca();
    var valueStart = match.df();
    var keyStart = (span.rb_1 + (negate ? 1 : 0) | 0) + (exact ? 1 : 0) | 0;
    var parsed = Lexer$parseValue($this, substring(term, valueStart), true);
    var tmp_1 = negate;
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    var tmp$ret$3 = key.toLowerCase();
    return new Token(TokenKind$Term$instance, span, tmp_1, tmp$ret$3, op, parsed.ef_1, parsed.ff_1, parsed.gf_1, exact, new Span(keyStart, keyStart + key.length | 0));
  }
  var parsed_0 = Lexer$parseValue($this, term, false);
  return new Token(TokenKind$Term$instance, span, negate, null, Op$EQ$getInstance(), parsed_0.ef_1, parsed_0.ff_1, parsed_0.gf_1, exact);
}
function Lexer$KeyOpMatch(key, op, valueStart) {
  this.af_1 = key;
  this.bf_1 = op;
  this.cf_1 = valueStart;
}
protoOf(Lexer$KeyOpMatch).ba = function () {
  return this.af_1;
};
protoOf(Lexer$KeyOpMatch).ca = function () {
  return this.bf_1;
};
protoOf(Lexer$KeyOpMatch).df = function () {
  return this.cf_1;
};
protoOf(Lexer$KeyOpMatch).toString = function () {
  return 'KeyOpMatch(' + 'key=' + this.af_1 + ', ' + 'op=' + this.bf_1.toString() + ', ' + 'valueStart=' + this.cf_1 + ')';
};
protoOf(Lexer$KeyOpMatch).hashCode = function () {
  var result = getStringHashCode(this.af_1);
  result = imul_0(result, 31) + this.bf_1.hashCode() | 0;
  result = imul_0(result, 31) + this.cf_1 | 0;
  return result;
};
protoOf(Lexer$KeyOpMatch).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Lexer$KeyOpMatch))
    return false;
  if (!(this.af_1 === other.af_1))
    return false;
  if (!this.bf_1.equals(other.bf_1))
    return false;
  if (!(this.cf_1 === other.cf_1))
    return false;
  return true;
};
function Lexer$findKeyOp($this, term) {
  var inductionVariable = 0;
  var last = charSequenceLength(term) - 1 | 0;
  if (inductionVariable <= last)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      var _iterator__ex2g4s = Op$Companion$getInstance().tb_1.i();
      $l$loop_0: while (_iterator__ex2g4s.j()) {
        var op = _iterator__ex2g4s.k();
        if ((i + op.wb_1.length | 0) >= term.length)
          continue $l$loop_0;
        if (!regionMatches(term, i, op.wb_1, 0, op.wb_1.length))
          continue $l$loop_0;
        var key = substring_0(term, 0, i);
        if ($this.hf_1.b8(key)) {
          return new Lexer$KeyOpMatch(key, op, i + op.wb_1.length | 0);
        }
      }
    }
     while (inductionVariable <= last);
  return null;
}
function Lexer$ParsedValue(value, regex, regexFlags) {
  this.ef_1 = value;
  this.ff_1 = regex;
  this.gf_1 = regexFlags;
}
protoOf(Lexer$ParsedValue).toString = function () {
  return 'ParsedValue(' + 'value=' + this.ef_1 + ', ' + 'regex=' + this.ff_1 + ', ' + 'regexFlags=' + this.gf_1 + ')';
};
protoOf(Lexer$ParsedValue).hashCode = function () {
  var result = getStringHashCode(this.ef_1);
  result = imul_0(result, 31) + getBooleanHashCode(this.ff_1) | 0;
  result = imul_0(result, 31) + getStringHashCode(this.gf_1) | 0;
  return result;
};
protoOf(Lexer$ParsedValue).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Lexer$ParsedValue))
    return false;
  if (!(this.ef_1 === other.ef_1))
    return false;
  if (!(this.ff_1 === other.ff_1))
    return false;
  if (!(this.gf_1 === other.gf_1))
    return false;
  return true;
};
function Lexer$parseValue($this, raw, allowRegex) {
  if (raw.length >= 2) {
    var first = charCodeAt(raw, 0);
    if ((first === Char$__init__impl__fq95zl(34) || first === Char$__init__impl__fq95zl(39)) && last_0(raw) === first) {
      return new Lexer$ParsedValue(substring_0(raw, 1, raw.length - 1 | 0), false, '');
    }
    if (allowRegex && first === Char$__init__impl__fq95zl(47)) {
      var m = $this.if_1.f8(raw);
      if (!(m == null)) {
        return new Lexer$ParsedValue(m.f9().m(1), true, m.f9().m(2));
      }
    }
  }
  return new Lexer$ParsedValue(raw, false, '');
}
function Lexer() {
  Lexer$instance = this;
  this.hf_1 = Regex$Regex_init_$Create$('^[a-zA-Z]+$');
  this.if_1 = Regex$Regex_init_$Create$('^/(.+)/([a-zA-Z]*)$');
}
protoOf(Lexer).jf = function (query) {
  var tokens = ArrayList$ArrayList_init_$Create$();
  var i = 0;
  var n = query.length;
  $l$loop_6: while (i < n) {
    var ch = charCodeAt(query, i);
    if (isWhitespace(ch)) {
      i = i + 1 | 0;
      continue $l$loop_6;
    }
    if (ch === Char$__init__impl__fq95zl(40)) {
      tokens.h(new Token(TokenKind$LParen$instance, new Span(i, i + 1 | 0)));
      i = i + 1 | 0;
      continue $l$loop_6;
    }
    if (ch === Char$__init__impl__fq95zl(41)) {
      tokens.h(new Token(TokenKind$RParen$instance, new Span(i, i + 1 | 0)));
      i = i + 1 | 0;
      continue $l$loop_6;
    }
    var start = i;
    var inQuote = false;
    var quoteChar = null;
    $l$loop_5: while (i < n) {
      var c = charCodeAt(query, i);
      if (inQuote) {
        var tmp = quoteChar;
        if (equals(new Char(c), tmp == null ? null : new Char(tmp))) {
          inQuote = false;
          quoteChar = null;
        }
        i = i + 1 | 0;
        continue $l$loop_5;
      }
      if (c === Char$__init__impl__fq95zl(34) || c === Char$__init__impl__fq95zl(39)) {
        inQuote = true;
        quoteChar = c;
        i = i + 1 | 0;
        continue $l$loop_5;
      }
      if (isWhitespace(c))
        break $l$loop_5;
      if (c === Char$__init__impl__fq95zl(40) || c === Char$__init__impl__fq95zl(41))
        break $l$loop_5;
      i = i + 1 | 0;
    }
    var span = new Span(start, i);
    if (i === start)
      continue $l$loop_6;
    tokens.h(Lexer$buildTerm(this, substring_0(query, start, i), span));
  }
  return tokens;
};
var ManaCostMatch$instance;
function ManaCostMatch$isPip($this, half) {
  return half.length === 1 && contains_1('WUBRG', charCodeAt(half, 0));
}
function ManaCostMatch$CostColors(pips, requirements) {
  this.kf_1 = pips;
  this.lf_1 = requirements;
}
function ManaCostMatch$isSubBag($this, sub, sup) {
  var j = 0;
  var inductionVariable = 0;
  var last = sub.length;
  while (inductionVariable < last) {
    var s = sub[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    while (j < sup.length && compareTo(sup[j], s) < 0) {
      j = j + 1 | 0;
    }
    if (j === sup.length || !(sup[j] === s))
      return false;
    j = j + 1 | 0;
  }
  return true;
}
function ManaCostMatch$ManaCostMatch$predicate$lambda($op, $wanted) {
  return function (have) {
    var tmp0_subject = $op;
    switch (tmp0_subject.t1_1) {
      case 0:
      case 1:
        var tmp = contentEquals(have, $wanted);
        break;
      case 2:
        tmp = !contentEquals(have, $wanted);
        break;
      case 4:
        tmp = ManaCostMatch$isSubBag(ManaCostMatch$instance, $wanted, have);
        break;
      case 3:
        tmp = ManaCostMatch$isSubBag(ManaCostMatch$instance, have, $wanted);
        break;
      case 6:
        tmp = (have.length > $wanted.length && ManaCostMatch$isSubBag(ManaCostMatch$instance, $wanted, have));
        break;
      case 5:
        tmp = (have.length < $wanted.length && ManaCostMatch$isSubBag(ManaCostMatch$instance, have, $wanted));
        break;
      default:
        throwNoWhenBranchMatchedException(tmp0_subject);
        break;
    }
    return tmp;
  };
}
function ManaCostMatch() {
}
protoOf(ManaCostMatch).mf = function (value) {
  var symbols = ArrayList$ArrayList_init_$Create$();
  var i = 0;
  $l$loop: while (i < value.length) {
    var ch = charCodeAt(value, i);
    if (ch === Char$__init__impl__fq95zl(123)) {
      var close = indexOf_1(value, Char$__init__impl__fq95zl(125), i + 1 | 0);
      if (close === -1)
        break $l$loop;
      // Inline function 'kotlin.text.uppercase' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.collections.plusAssign' call
      var element = substring_0(value, i + 1 | 0, close).toUpperCase();
      symbols.h(element);
      i = close + 1 | 0;
    } else if (isWhitespace(ch)) {
      i = i + 1 | 0;
    } else if (isDigit(ch)) {
      var j = i;
      while (j < value.length && isDigit(charCodeAt(value, j))) {
        j = j + 1 | 0;
      }
      // Inline function 'kotlin.collections.plusAssign' call
      var element_0 = substring_0(value, i, j);
      symbols.h(element_0);
      i = j;
    } else if (isLetter(ch)) {
      // Inline function 'kotlin.text.uppercase' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.collections.plusAssign' call
      var element_1 = toString(ch).toUpperCase();
      symbols.h(element_1);
      i = i + 1 | 0;
    } else {
      i = i + 1 | 0;
    }
  }
  return symbols;
};
protoOf(ManaCostMatch).nf = function (manaCost) {
  var symbols = ArrayList$ArrayList_init_$Create$();
  var i = indexOf_1(manaCost, Char$__init__impl__fq95zl(123));
  $l$loop: while (!(i === -1)) {
    var close = indexOf_1(manaCost, Char$__init__impl__fq95zl(125), i + 1 | 0);
    if (close === -1)
      break $l$loop;
    if (close > (i + 1 | 0)) {
      // Inline function 'kotlin.text.uppercase' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.collections.plusAssign' call
      var element = substring_0(manaCost, i + 1 | 0, close).toUpperCase();
      symbols.h(element);
    }
    i = indexOf_1(manaCost, Char$__init__impl__fq95zl(123), close + 1 | 0);
  }
  return symbols;
};
protoOf(ManaCostMatch).of = function (color) {
  switch (color) {
    case 'WHITE':
      return Char$__init__impl__fq95zl(87);
    case 'BLUE':
      return Char$__init__impl__fq95zl(85);
    case 'BLACK':
      return Char$__init__impl__fq95zl(66);
    case 'RED':
      return Char$__init__impl__fq95zl(82);
    case 'GREEN':
      return Char$__init__impl__fq95zl(71);
    default:
      return null;
  }
};
protoOf(ManaCostMatch).pf = function (colors) {
  // Inline function 'kotlin.collections.mapNotNull' call
  // Inline function 'kotlin.collections.mapNotNullTo' call
  var destination = ArrayList$ArrayList_init_$Create$();
  // Inline function 'kotlin.collections.forEach' call
  var _iterator__ex2g4s = colors.i();
  while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    var tmp = this.of(element);
    var tmp0_safe_receiver = tmp == null ? null : new Char(tmp);
    if (tmp0_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      destination.h(tmp0_safe_receiver);
    }
  }
  return joinToString_0(destination, '');
};
protoOf(ManaCostMatch).qf = function (symbols) {
  var pips = StringBuilder$StringBuilder_init_$Create$_0();
  var requirements = ArrayList$ArrayList_init_$Create$();
  var inductionVariable = 0;
  var last = symbols.length;
  $l$loop_1: while (inductionVariable < last) {
    var sym = symbols[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    var halves = split(sym, charArrayOf([Char$__init__impl__fq95zl(47)]));
    var _iterator__ex2g4s = halves.i();
    while (_iterator__ex2g4s.j()) {
      var h = _iterator__ex2g4s.k();
      if (ManaCostMatch$isPip(this, h) && !contains_1(pips, charCodeAt(h, 0))) {
        pips.z5(charCodeAt(h, 0));
      }
    }
    if (halves.l() === 1) {
      if (ManaCostMatch$isPip(this, sym)) {
        // Inline function 'kotlin.collections.plusAssign' call
        requirements.h(sym);
      }
      continue $l$loop_1;
    }
    if (halves.j1('P'))
      continue $l$loop_1;
    var tmp$ret$1;
    $l$block_1: {
      // Inline function 'kotlin.collections.any' call
      var tmp;
      if (isInterface(halves, Collection)) {
        tmp = halves.n();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$1 = false;
        break $l$block_1;
      }
      var _iterator__ex2g4s_0 = halves.i();
      while (_iterator__ex2g4s_0.j()) {
        var element = _iterator__ex2g4s_0.k();
        var tmp_0;
        // Inline function 'kotlin.text.isNotEmpty' call
        if (charSequenceLength(element) > 0) {
          var tmp$ret$4;
          $l$block_0: {
            // Inline function 'kotlin.text.all' call
            var inductionVariable_0 = 0;
            while (inductionVariable_0 < charSequenceLength(element)) {
              var element_0 = charSequenceGet(element, inductionVariable_0);
              inductionVariable_0 = inductionVariable_0 + 1 | 0;
              if (!isDigit(element_0)) {
                tmp$ret$4 = false;
                break $l$block_0;
              }
            }
            tmp$ret$4 = true;
          }
          tmp_0 = tmp$ret$4;
        } else {
          tmp_0 = false;
        }
        if (tmp_0) {
          tmp$ret$1 = true;
          break $l$block_1;
        }
      }
      tmp$ret$1 = false;
    }
    if (tmp$ret$1)
      continue $l$loop_1;
    // Inline function 'kotlin.collections.filter' call
    // Inline function 'kotlin.collections.filterTo' call
    var destination = ArrayList$ArrayList_init_$Create$();
    var _iterator__ex2g4s_1 = halves.i();
    while (_iterator__ex2g4s_1.j()) {
      var element_1 = _iterator__ex2g4s_1.k();
      if (ManaCostMatch$isPip(this, element_1)) {
        destination.h(element_1);
      }
    }
    // Inline function 'kotlin.collections.plusAssign' call
    var element_2 = joinToString_0(destination, '');
    requirements.h(element_2);
  }
  var tmp_1 = pips.toString();
  // Inline function 'kotlin.collections.toTypedArray' call
  var tmp$ret$10 = copyToArray(requirements);
  return new ManaCostMatch$CostColors(tmp_1, tmp$ret$10);
};
protoOf(ManaCostMatch).rf = function (cost, identityPips, allowedPips) {
  var inductionVariable = 0;
  var last = identityPips.length;
  while (inductionVariable < last) {
    var pip = charCodeAt(identityPips, inductionVariable);
    inductionVariable = inductionVariable + 1 | 0;
    if (!contains_1(allowedPips, pip) && !contains_1(cost.kf_1, pip))
      return false;
  }
  var indexedObject = cost.lf_1;
  var inductionVariable_0 = 0;
  var last_0 = indexedObject.length;
  while (inductionVariable_0 < last_0) {
    var req = indexedObject[inductionVariable_0];
    inductionVariable_0 = inductionVariable_0 + 1 | 0;
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlin.text.none' call
      var inductionVariable_1 = 0;
      while (inductionVariable_1 < charSequenceLength(req)) {
        var element = charSequenceGet(req, inductionVariable_1);
        inductionVariable_1 = inductionVariable_1 + 1 | 0;
        if (contains_1(allowedPips, element)) {
          tmp$ret$0 = false;
          break $l$block;
        }
      }
      tmp$ret$0 = true;
    }
    if (tmp$ret$0)
      return false;
  }
  return true;
};
protoOf(ManaCostMatch).sf = function (op, queryValue) {
  // Inline function 'kotlin.collections.toTypedArray' call
  var this_0 = sorted(this.mf(queryValue));
  var wanted = copyToArray(this_0);
  return ManaCostMatch$ManaCostMatch$predicate$lambda(op, wanted);
};
function MatcherResult$Ok(predicate) {
  this.ye_1 = predicate;
}
protoOf(MatcherResult$Ok).toString = function () {
  return 'Ok(' + 'predicate=' + toString_1(this.ye_1) + ')';
};
protoOf(MatcherResult$Ok).hashCode = function () {
  return hashCode_0(this.ye_1);
};
protoOf(MatcherResult$Ok).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof MatcherResult$Ok))
    return false;
  if (!equals(this.ye_1, other.ye_1))
    return false;
  return true;
};
function MatcherResult$Err(message, suggestion) {
  suggestion = suggestion === VOID ? null : suggestion;
  this.we_1 = message;
  this.xe_1 = suggestion;
}
protoOf(MatcherResult$Err).toString = function () {
  return 'Err(' + 'message=' + this.we_1 + ', ' + 'suggestion=' + this.xe_1 + ')';
};
protoOf(MatcherResult$Err).hashCode = function () {
  var result = getStringHashCode(this.we_1);
  result = imul_0(result, 31) + (this.xe_1 == null ? 0 : getStringHashCode(this.xe_1)) | 0;
  return result;
};
protoOf(MatcherResult$Err).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof MatcherResult$Err))
    return false;
  if (!(this.we_1 === other.we_1))
    return false;
  if (!(this.xe_1 == other.xe_1))
    return false;
  return true;
};
var Matchers$instance;
function Matchers$getInstance() {
  if (Matchers$instance == null)
    new Matchers();
  return Matchers$instance;
}
function Matchers$ok($this, p) {
  return new MatcherResult$Ok(p);
}
function Matchers$err($this, message, suggestion) {
  suggestion = suggestion === VOID ? null : suggestion;
  return new MatcherResult$Err(message, suggestion);
}
function Matchers$NumericField(label, get) {
  this.tf_1 = label;
  this.uf_1 = get;
}
function Matchers$numericCompare($this, op, a, b) {
  switch (op.t1_1) {
    case 0:
    case 1:
      var tmp = a === b;
      break;
    case 2:
      tmp = !(a === b);
      break;
    case 5:
      tmp = a < b;
      break;
    case 3:
      tmp = a <= b;
      break;
    case 6:
      tmp = a > b;
      break;
    case 4:
      tmp = a >= b;
      break;
    default:
      throwNoWhenBranchMatchedException(op);
      break;
  }
  return tmp;
}
function Matchers$symbol($this, op) {
  switch (op.t1_1) {
    case 0:
    case 1:
      var tmp = '=';
      break;
    case 2:
      tmp = '\u2260';
      break;
    case 5:
      tmp = '<';
      break;
    case 3:
      tmp = '\u2264';
      break;
    case 6:
      tmp = '>';
      break;
    case 4:
      tmp = '\u2265';
      break;
    default:
      throwNoWhenBranchMatchedException(op);
      break;
  }
  return tmp;
}
function Matchers$numeric($this, aliases, description) {
  var field = getValue($this.xd_1, first(aliases));
  var tmp = Matchers$Matchers$numeric$lambda(field);
  return Matchers$entry($this, aliases, $this.ud_1, description, tmp, Matchers$Matchers$numeric$lambda_0(field));
}
function Matchers$lowercaseTest($this, atom) {
  if (atom.wc_1)
    return null;
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var needle = atom.vc_1.toLowerCase();
  var tmp;
  if (atom.yc_1) {
    tmp = Matchers$Matchers$lowercaseTest$lambda(needle);
  } else {
    tmp = Matchers$Matchers$lowercaseTest$lambda_0(needle);
  }
  return tmp;
}
function Matchers$anyName($this, c, test) {
  var tmp;
  if (test(c.wf())) {
    tmp = true;
  } else {
    var tmp0_safe_receiver = c.vf();
    var tmp_0;
    if (tmp0_safe_receiver == null) {
      tmp_0 = null;
    } else {
      // Inline function 'kotlin.let' call
      tmp_0 = test(tmp0_safe_receiver);
    }
    tmp = tmp_0 === true;
  }
  if (tmp)
    return true;
  var printed = c.xf();
  var inductionVariable = 0;
  var last = printed.l() - 1 | 0;
  if (inductionVariable <= last)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      if (test(printed.m(i)))
        return true;
    }
     while (inductionVariable <= last);
  return false;
}
function Matchers$anyOf($this, values, test) {
  var inductionVariable = 0;
  var last = values.length;
  while (inductionVariable < last) {
    var v = values[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    if (test(v))
      return true;
  }
  return false;
}
function Matchers$containsAll($this, have, wanted) {
  var inductionVariable = 0;
  var last = wanted.length;
  while (inductionVariable < last) {
    var w = wanted[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    if (!contains(have, w))
      return false;
  }
  return true;
}
function Matchers$allIn($this, have, allowed) {
  var inductionVariable = 0;
  var last = have.length;
  while (inductionVariable < last) {
    var h = have[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    if (!contains(allowed, h))
      return false;
  }
  return true;
}
function Matchers$anyContains($this, values, needle) {
  var inductionVariable = 0;
  var last = values.length;
  while (inductionVariable < last) {
    var v = values[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    if (containsText(v, needle))
      return true;
  }
  return false;
}
function Matchers$typeWords($this, atom) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var tmp0 = atom.vc_1.toLowerCase();
  // Inline function 'kotlin.text.split' call
  // Inline function 'kotlin.collections.filter' call
  var tmp0_0 = Regex$Regex_init_$Create$('\\s+').o8(tmp0, 0);
  // Inline function 'kotlin.collections.filterTo' call
  var destination = ArrayList$ArrayList_init_$Create$();
  var _iterator__ex2g4s = tmp0_0.i();
  while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    // Inline function 'kotlin.text.isNotEmpty' call
    if (charSequenceLength(element) > 0) {
      destination.h(element);
    }
  }
  return destination;
}
function Matchers$colorList($this, set) {
  // Inline function 'kotlin.collections.filter' call
  var tmp0 = $this.ce_1;
  // Inline function 'kotlin.collections.filterTo' call
  var destination = ArrayList$ArrayList_init_$Create$();
  var _iterator__ex2g4s = tmp0.i();
  while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    if (set.j1(element)) {
      destination.h(element);
    }
  }
  // Inline function 'kotlin.collections.map' call
  // Inline function 'kotlin.collections.mapTo' call
  var destination_0 = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(destination, 10));
  var _iterator__ex2g4s_0 = destination.i();
  while (_iterator__ex2g4s_0.j()) {
    var item = _iterator__ex2g4s_0.k();
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    var tmp$ret$5 = item.toLowerCase();
    destination_0.h(tmp$ret$5);
  }
  var words = destination_0;
  switch (words.l()) {
    case 0:
      return 'no colours';
    case 1:
      return words.m(0);
    default:
      return joinToString_0(dropLast(words, 1), ', ') + ' and ' + last(words);
  }
}
function Matchers$color($this, aliases, description, label, atMostByCastability, get) {
  var tmp = Matchers$Matchers$color$lambda(atMostByCastability, get);
  return Matchers$entry($this, aliases, $this.vd_1, description, tmp, Matchers$Matchers$color$lambda_0(label, atMostByCastability));
}
function Matchers$rarityRank($this, rarity) {
  switch (rarity) {
    case 'COMMON':
      return 1;
    case 'UNCOMMON':
      return 2;
    case 'RARE':
      return 3;
    case 'MYTHIC':
      return 4;
    case 'SPECIAL':
      return 5;
    case 'BONUS':
      return 6;
    default:
      return null;
  }
}
function Matchers$entry($this, aliases, ops, description, build, explain) {
  return new Matchers$entry$1(aliases, ops, description, build, explain);
}
function Matchers$levenshtein($this, a, b) {
  if (a === b)
    return 0;
  // Inline function 'kotlin.text.isEmpty' call
  if (charSequenceLength(a) === 0)
    return b.length;
  // Inline function 'kotlin.text.isEmpty' call
  if (charSequenceLength(b) === 0)
    return a.length;
  var tmp = 0;
  var tmp_0 = b.length + 1 | 0;
  var tmp_1 = new Int32Array(tmp_0);
  while (tmp < tmp_0) {
    var tmp_2 = tmp;
    tmp_1[tmp_2] = tmp_2;
    tmp = tmp + 1 | 0;
  }
  var prev = tmp_1;
  var curr = new Int32Array(b.length + 1 | 0);
  var inductionVariable = 1;
  var last = a.length;
  if (inductionVariable <= last)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      curr[0] = i;
      var inductionVariable_0 = 1;
      var last_0 = b.length;
      if (inductionVariable_0 <= last_0)
        do {
          var j = inductionVariable_0;
          inductionVariable_0 = inductionVariable_0 + 1 | 0;
          var cost = charCodeAt(a, i - 1 | 0) === charCodeAt(b, j - 1 | 0) ? 0 : 1;
          var tmp0 = curr[j - 1 | 0] + 1 | 0;
          var tmp2 = prev[j] + 1 | 0;
          // Inline function 'kotlin.comparisons.minOf' call
          var c = prev[j - 1 | 0] + cost | 0;
          curr[j] = Math.min(tmp0, tmp2, c);
        }
         while (!(j === last_0));
      // Inline function 'kotlin.collections.copyOf' call
      // Inline function 'kotlin.js.asDynamic' call
      prev = curr.slice();
    }
     while (!(i === last));
  return prev[b.length];
}
function Matchers$Matchers$ALWAYS_TRUE$lambda(it) {
  return true;
}
function Matchers$Matchers$ALWAYS_FALSE$lambda(it) {
  return false;
}
function Matchers$Matchers$FIELDS$lambda(it) {
  return it.yf();
}
function Matchers$Matchers$FIELDS$lambda_0(it) {
  return it.yf();
}
function Matchers$Matchers$FIELDS$lambda_1(it) {
  return it.yf();
}
function Matchers$Matchers$FIELDS$lambda_2(it) {
  return Matchers$getInstance().ag(it.zf());
}
function Matchers$Matchers$FIELDS$lambda_3(it) {
  return Matchers$getInstance().ag(it.zf());
}
function Matchers$Matchers$FIELDS$lambda_4(it) {
  return Matchers$getInstance().ag(it.bg());
}
function Matchers$Matchers$FIELDS$lambda_5(it) {
  return Matchers$getInstance().ag(it.bg());
}
function Matchers$Matchers$FIELDS$lambda_6(it) {
  return Matchers$getInstance().ag(it.cg());
}
function Matchers$Matchers$FIELDS$lambda_7(it) {
  return Matchers$getInstance().ag(it.cg());
}
function Matchers$Matchers$numeric$lambda$lambda($field, $ref, $atom) {
  return function (c) {
    var left = $field.uf_1(c);
    var right = $ref.uf_1(c);
    return !(left == null) && !(right == null) && Matchers$numericCompare(Matchers$getInstance(), $atom.uc_1, left, right);
  };
}
function Matchers$Matchers$numeric$lambda$lambda_0($field, $atom, $n) {
  return function (c) {
    var tmp0_safe_receiver = $field.uf_1(c);
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.let' call
      tmp = Matchers$numericCompare(Matchers$getInstance(), $atom.uc_1, tmp0_safe_receiver, $n);
    }
    var tmp1_elvis_lhs = tmp;
    return tmp1_elvis_lhs == null ? false : tmp1_elvis_lhs;
  };
}
function Matchers$Matchers$numeric$lambda($field) {
  return function (atom) {
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.text.trim' call
    var this_0 = atom.vc_1.toLowerCase();
    var v = toString_1(trim(isCharSequence(this_0) ? this_0 : THROW_CCE()));
    var ref = Matchers$getInstance().xd_1.p1(v);
    var n = toIntOrNull(v);
    var tmp;
    if (!(ref == null)) {
      var tmp_0 = Matchers$getInstance();
      tmp = Matchers$ok(tmp_0, Matchers$Matchers$numeric$lambda$lambda($field, ref, atom));
    } else if (n == null) {
      tmp = Matchers$err(Matchers$getInstance(), 'Expected a number or field reference (cmc/pow/tou/loy), got "' + atom.vc_1 + '".');
    } else {
      var tmp_1 = Matchers$getInstance();
      tmp = Matchers$ok(tmp_1, Matchers$Matchers$numeric$lambda$lambda_0($field, atom, n));
    }
    return tmp;
  };
}
function Matchers$Matchers$numeric$lambda_0($field) {
  return function (atom) {
    var tmp = Matchers$getInstance().xd_1;
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.text.trim' call
    var this_0 = atom.vc_1.toLowerCase();
    var tmp$ret$2 = toString_1(trim(isCharSequence(this_0) ? this_0 : THROW_CCE()));
    var ref = tmp.p1(tmp$ret$2);
    var tmp_0 = Matchers$symbol(Matchers$getInstance(), atom.uc_1);
    var tmp1_elvis_lhs = ref == null ? null : ref.tf_1;
    var tmp_1;
    if (tmp1_elvis_lhs == null) {
      // Inline function 'kotlin.text.trim' call
      var this_1 = atom.vc_1;
      tmp_1 = toString_1(trim(isCharSequence(this_1) ? this_1 : THROW_CCE()));
    } else {
      tmp_1 = tmp1_elvis_lhs;
    }
    return $field.tf_1 + ' ' + tmp_0 + ' ' + tmp_1;
  };
}
function Matchers$Matchers$textTest$lambda($needle) {
  return function (s) {
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    return s.toLowerCase() === $needle;
  };
}
function Matchers$Matchers$textTest$lambda_0($needle) {
  return function (s) {
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    var tmp$ret$0 = s.toLowerCase();
    return containsText(tmp$ret$0, $needle);
  };
}
function Matchers$Matchers$lowercaseTest$lambda($needle) {
  return function (s) {
    return s === $needle;
  };
}
function Matchers$Matchers$lowercaseTest$lambda_0($needle) {
  return function (s) {
    return containsText(s, $needle);
  };
}
function Matchers$Matchers$nameMatcher$lambda(atom) {
  var _destruct__k2r9zo = Matchers$getInstance().dg(atom);
  var test = _destruct__k2r9zo.ba();
  var error = _destruct__k2r9zo.ca();
  var tmp;
  if (test == null) {
    tmp = Matchers$err(Matchers$getInstance(), ensureNotNull(error));
  } else {
    // Inline function 'kotlin.text.isEmpty' call
    var this_0 = atom.vc_1;
    if (charSequenceLength(this_0) === 0) {
      tmp = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().sd_1);
    } else {
      var lower = Matchers$lowercaseTest(Matchers$getInstance(), atom);
      var tmp_0;
      if (!(lower == null)) {
        var tmp_1 = Matchers$getInstance();
        tmp_0 = Matchers$ok(tmp_1, Matchers$Matchers$nameMatcher$lambda$lambda(lower));
      } else {
        var tmp_2 = Matchers$getInstance();
        tmp_0 = Matchers$ok(tmp_2, Matchers$Matchers$nameMatcher$lambda$lambda_0(test));
      }
      tmp = tmp_0;
    }
  }
  return tmp;
}
function Matchers$Matchers$nameMatcher$lambda$lambda($lower) {
  return function (c) {
    return Matchers$anyOf(Matchers$getInstance(), c.eg().pg(), $lower);
  };
}
function Matchers$Matchers$nameMatcher$lambda$lambda_0($test) {
  return function (c) {
    return Matchers$anyName(Matchers$getInstance(), c, $test);
  };
}
function Matchers$Matchers$nameMatcher$lambda_0(atom) {
  return atom.wc_1 ? 'name matches /' + atom.vc_1 + '/' : atom.yc_1 ? 'name is "' + atom.vc_1 + '"' : 'name contains "' + atom.vc_1 + '"';
}
function Matchers$Matchers$oracleMatcher$lambda(atom) {
  var _destruct__k2r9zo = Matchers$getInstance().dg(atom.cd(VOID, VOID, VOID, VOID, VOID, false));
  var test = _destruct__k2r9zo.ba();
  var error = _destruct__k2r9zo.ca();
  var tmp;
  if (test == null) {
    tmp = Matchers$err(Matchers$getInstance(), ensureNotNull(error));
  } else {
    // Inline function 'kotlin.text.isEmpty' call
    var this_0 = atom.vc_1;
    if (charSequenceLength(this_0) === 0) {
      tmp = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().sd_1);
    } else {
      var lower = Matchers$lowercaseTest(Matchers$getInstance(), atom.cd(VOID, VOID, VOID, VOID, VOID, false));
      var tmp_0;
      if (!(lower == null)) {
        var tmp_1 = Matchers$getInstance();
        tmp_0 = Matchers$ok(tmp_1, Matchers$Matchers$oracleMatcher$lambda$lambda(lower));
      } else {
        var tmp_2 = Matchers$getInstance();
        tmp_0 = Matchers$ok(tmp_2, Matchers$Matchers$oracleMatcher$lambda$lambda_0(test));
      }
      tmp = tmp_0;
    }
  }
  return tmp;
}
function Matchers$Matchers$oracleMatcher$lambda$lambda($lower) {
  return function (c) {
    return $lower(c.eg().qg());
  };
}
function Matchers$Matchers$oracleMatcher$lambda$lambda_0($test) {
  return function (c) {
    var tmp0_elvis_lhs = c.qg();
    return $test(tmp0_elvis_lhs == null ? '' : tmp0_elvis_lhs);
  };
}
function Matchers$Matchers$oracleMatcher$lambda_0(atom) {
  return atom.wc_1 ? 'rules text matches /' + atom.vc_1 + '/' : 'rules text contains "' + atom.vc_1 + '"';
}
function Matchers$Matchers$typeMatcher$lambda(atom) {
  var words = Matchers$typeWords(Matchers$getInstance(), atom);
  var tmp;
  if (words.n()) {
    tmp = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().sd_1);
  } else {
    // Inline function 'kotlin.collections.toTypedArray' call
    var all = copyToArray(words);
    var tmp_0 = Matchers$getInstance();
    tmp = Matchers$ok(tmp_0, Matchers$Matchers$typeMatcher$lambda$lambda(all));
  }
  return tmp;
}
function Matchers$Matchers$typeMatcher$lambda$lambda($all) {
  return function (c) {
    var ok = true;
    var typeLine = c.eg().rg();
    var indexedObject = $all;
    var inductionVariable = 0;
    var last = indexedObject.length;
    $l$loop: while (inductionVariable < last) {
      var w = indexedObject[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      if (!Matchers$anyContains(Matchers$getInstance(), typeLine, w)) {
        ok = false;
        break $l$loop;
      }
    }
    return ok;
  };
}
function Matchers$Matchers$typeMatcher$lambda_0(atom) {
  var tmp = Matchers$typeWords(Matchers$getInstance(), atom);
  return 'type line has ' + joinToString_0(tmp, ' and ', VOID, VOID, VOID, VOID, Matchers$Matchers$typeMatcher$lambda$lambda_0);
}
function Matchers$Matchers$typeMatcher$lambda$lambda_0(it) {
  return '"' + it + '"';
}
function Matchers$Matchers$color$lambda$lambda($atom, $get, $parsed) {
  return function (c) {
    return Matchers$numericCompare(Matchers$getInstance(), $atom.uc_1, $get(c.eg()).length, $parsed.kd_1);
  };
}
function Matchers$Matchers$color$lambda$lambda_0($get) {
  return function (c) {
    // Inline function 'kotlin.collections.isEmpty' call
    return $get(c.eg()).length === 0;
  };
}
function Matchers$Matchers$color$lambda$lambda_1($get) {
  return function (c) {
    return $get(c.eg()).length >= 2;
  };
}
function Matchers$Matchers$color$lambda$lambda_2($get) {
  return function (c) {
    return $get(c.eg()).length === 1;
  };
}
function Matchers$Matchers$color$lambda$lambda_3($get, $wantedArray) {
  return function (c) {
    return Matchers$containsAll(Matchers$getInstance(), $get(c.eg()), $wantedArray);
  };
}
function Matchers$Matchers$color$lambda$lambda_4($get, $wanted, $wantedArray) {
  return function (c) {
    var cs = $get(c.eg());
    return cs.length === $wanted.l() && Matchers$containsAll(Matchers$getInstance(), cs, $wantedArray);
  };
}
function Matchers$Matchers$color$lambda$lambda_5($pips) {
  return function (c) {
    var v = c.eg();
    return ManaCostMatch$instance.rf(v.sg(), v.tg(), $pips);
  };
}
function Matchers$Matchers$color$lambda$lambda_6($get, $wantedArray) {
  return function (c) {
    return Matchers$allIn(Matchers$getInstance(), $get(c.eg()), $wantedArray);
  };
}
function Matchers$Matchers$color$lambda$lambda_7($get, $wanted, $wantedArray) {
  return function (c) {
    var cs = $get(c.eg());
    return cs.length > $wanted.l() && Matchers$containsAll(Matchers$getInstance(), cs, $wantedArray);
  };
}
function Matchers$Matchers$color$lambda$lambda_8($get, $wanted, $wantedArray) {
  return function (c) {
    var cs = $get(c.eg());
    return cs.length < $wanted.l() && Matchers$allIn(Matchers$getInstance(), cs, $wantedArray);
  };
}
function Matchers$Matchers$color$lambda($atMostByCastability, $get) {
  return function (atom) {
    var parsed = ColorSugar$getInstance().pd(atom.vc_1);
    var tmp;
    if (parsed instanceof ColorSugar$ColorParse$Error) {
      tmp = Matchers$err(Matchers$getInstance(), parsed.ld_1);
    } else {
      if (parsed instanceof ColorSugar$ColorParse$Count) {
        var tmp_0 = Matchers$getInstance();
        tmp = Matchers$ok(tmp_0, Matchers$Matchers$color$lambda$lambda(atom, $get, parsed));
      } else {
        if (parsed instanceof ColorSugar$ColorParse$Colorless) {
          switch (atom.uc_1.t1_1) {
            case 0:
            case 1:
              var tmp_1 = Matchers$getInstance();
              var tmp_2 = Matchers$ok(tmp_1, Matchers$Matchers$color$lambda$lambda_0($get));
              break;
            default:
              tmp_2 = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().td_1);
              break;
          }
          tmp = tmp_2;
        } else {
          if (parsed instanceof ColorSugar$ColorParse$Multi) {
            switch (atom.uc_1.t1_1) {
              case 0:
              case 1:
                var tmp_3 = Matchers$getInstance();
                var tmp_4 = Matchers$ok(tmp_3, Matchers$Matchers$color$lambda$lambda_1($get));
                break;
              default:
                tmp_4 = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().td_1);
                break;
            }
            tmp = tmp_4;
          } else {
            if (parsed instanceof ColorSugar$ColorParse$Mono) {
              switch (atom.uc_1.t1_1) {
                case 0:
                case 1:
                  var tmp_5 = Matchers$getInstance();
                  var tmp_6 = Matchers$ok(tmp_5, Matchers$Matchers$color$lambda$lambda_2($get));
                  break;
                default:
                  tmp_6 = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().td_1);
                  break;
              }
              tmp = tmp_6;
            } else {
              if (parsed instanceof ColorSugar$ColorParse$Colors) {
                var wanted = parsed.jd_1;
                // Inline function 'kotlin.collections.toTypedArray' call
                var wantedArray = copyToArray(wanted);
                var tmp3_subject = atom.uc_1;
                switch (tmp3_subject.t1_1) {
                  case 0:
                  case 4:
                    var tmp_7 = Matchers$getInstance();
                    var tmp_8 = Matchers$ok(tmp_7, Matchers$Matchers$color$lambda$lambda_3($get, wantedArray));
                    break;
                  case 1:
                    var tmp_9 = Matchers$getInstance();
                    tmp_8 = Matchers$ok(tmp_9, Matchers$Matchers$color$lambda$lambda_4($get, wanted, wantedArray));
                    break;
                  case 3:
                    var tmp_10;
                    if ($atMostByCastability) {
                      var pips = ManaCostMatch$instance.pf(wanted);
                      var tmp_11 = Matchers$getInstance();
                      tmp_10 = Matchers$ok(tmp_11, Matchers$Matchers$color$lambda$lambda_5(pips));
                    } else {
                      var tmp_12 = Matchers$getInstance();
                      tmp_10 = Matchers$ok(tmp_12, Matchers$Matchers$color$lambda$lambda_6($get, wantedArray));
                    }

                    tmp_8 = tmp_10;
                    break;
                  case 6:
                    var tmp_13 = Matchers$getInstance();
                    tmp_8 = Matchers$ok(tmp_13, Matchers$Matchers$color$lambda$lambda_7($get, wanted, wantedArray));
                    break;
                  case 5:
                    var tmp_14 = Matchers$getInstance();
                    tmp_8 = Matchers$ok(tmp_14, Matchers$Matchers$color$lambda$lambda_8($get, wanted, wantedArray));
                    break;
                  case 2:
                    tmp_8 = Matchers$err(Matchers$getInstance(), 'Unsupported operator "' + atom.uc_1.wb_1 + '" on color.');
                    break;
                  default:
                    throwNoWhenBranchMatchedException(tmp3_subject);
                    break;
                }
                tmp = tmp_8;
              } else {
                throwNoWhenBranchMatchedException(parsed);
              }
            }
          }
        }
      }
    }
    return tmp;
  };
}
function Matchers$Matchers$color$lambda_0($label, $atMostByCastability) {
  return function (atom) {
    var parsed = ColorSugar$getInstance().pd(atom.vc_1);
    var tmp;
    if (parsed instanceof ColorSugar$ColorParse$Error) {
      tmp = $label + ' is ' + atom.vc_1;
    } else {
      if (parsed instanceof ColorSugar$ColorParse$Count) {
        tmp = $label + ' has ' + Matchers$symbol(Matchers$getInstance(), atom.uc_1) + ' ' + parsed.kd_1 + ' colours';
      } else {
        if (parsed instanceof ColorSugar$ColorParse$Colorless) {
          tmp = $label + ' is colourless';
        } else {
          if (parsed instanceof ColorSugar$ColorParse$Multi) {
            tmp = $label + ' is multicoloured';
          } else {
            if (parsed instanceof ColorSugar$ColorParse$Mono) {
              tmp = $label + ' is a single colour';
            } else {
              if (parsed instanceof ColorSugar$ColorParse$Colors) {
                var cs = Matchers$colorList(Matchers$getInstance(), parsed.jd_1);
                var tmp0_subject = atom.uc_1;
                switch (tmp0_subject.t1_1) {
                  case 0:
                  case 4:
                    var tmp_0 = $label + ' includes ' + cs;
                    break;
                  case 1:
                    tmp_0 = $label + ' is exactly ' + cs;
                    break;
                  case 3:
                    tmp_0 = $atMostByCastability ? 'playable using only ' + cs : $label + ' is within ' + cs;
                    break;
                  case 6:
                    tmp_0 = $label + ' includes ' + cs + ' and more';
                    break;
                  case 5:
                    tmp_0 = $label + ' is strictly within ' + cs;
                    break;
                  case 2:
                    tmp_0 = $label + ' is not ' + cs;
                    break;
                  default:
                    throwNoWhenBranchMatchedException(tmp0_subject);
                    break;
                }
                tmp = tmp_0;
              } else {
                throwNoWhenBranchMatchedException(parsed);
              }
            }
          }
        }
      }
    }
    return tmp;
  };
}
function Matchers$Matchers$rarity$lambda(atom) {
  var tmp = Matchers$getInstance().de_1;
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var tmp$ret$0 = atom.vc_1.toLowerCase();
  var tmp0_elvis_lhs = tmp.p1(tmp$ret$0);
  var tmp_0;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.text.uppercase' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp_0 = atom.vc_1.toUpperCase();
  } else {
    tmp_0 = tmp0_elvis_lhs;
  }
  var target = tmp_0;
  var tmp1_subject = atom.uc_1;
  switch (tmp1_subject.t1_1) {
    case 0:
    case 1:
      var tmp_1 = Matchers$getInstance();
      var tmp_2 = Matchers$ok(tmp_1, Matchers$Matchers$rarity$lambda$lambda(target));
      break;
    case 2:
      var tmp_3 = Matchers$getInstance();
      tmp_2 = Matchers$ok(tmp_3, Matchers$Matchers$rarity$lambda$lambda_0(target));
      break;
    case 5:
    case 3:
    case 6:
    case 4:
      var wantedRank = Matchers$rarityRank(Matchers$getInstance(), target);
      var tmp_4;
      if (wantedRank == null) {
        tmp_4 = Matchers$err(Matchers$getInstance(), 'Cannot order "' + atom.vc_1 + '" \u2014 known rarities are common/uncommon/rare/mythic.');
      } else {
        var tmp_5 = Matchers$getInstance();
        tmp_4 = Matchers$ok(tmp_5, Matchers$Matchers$rarity$lambda$lambda_1(atom, wantedRank));
      }

      tmp_2 = tmp_4;
      break;
    default:
      throwNoWhenBranchMatchedException(tmp1_subject);
      break;
  }
  return tmp_2;
}
function Matchers$Matchers$rarity$lambda$lambda($target) {
  return function (c) {
    return c.ug() === $target;
  };
}
function Matchers$Matchers$rarity$lambda$lambda_0($target) {
  return function (c) {
    return !(c.ug() === $target);
  };
}
function Matchers$Matchers$rarity$lambda$lambda_1($atom, $wantedRank) {
  return function (c) {
    var tmp0_elvis_lhs = Matchers$rarityRank(Matchers$getInstance(), c.ug());
    var tmp;
    if (tmp0_elvis_lhs == null) {
      return false;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    var rank = tmp;
    return Matchers$numericCompare(Matchers$getInstance(), $atom.uc_1, rank, $wantedRank);
  };
}
function Matchers$Matchers$set$lambda(atom) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  // Inline function 'kotlin.text.trim' call
  var this_0 = atom.vc_1.toLowerCase();
  var target = toString_1(trim(isCharSequence(this_0) ? this_0 : THROW_CCE()));
  var tmp;
  // Inline function 'kotlin.text.isEmpty' call
  if (charSequenceLength(target) === 0) {
    tmp = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().sd_1);
  } else {
    var tmp_0 = Matchers$getInstance();
    tmp = Matchers$ok(tmp_0, Matchers$Matchers$set$lambda$lambda(target));
  }
  return tmp;
}
function Matchers$Matchers$set$lambda$lambda($target) {
  return function (c) {
    var tmp;
    var tmp0_safe_receiver = c.vg();
    var tmp_0;
    if (tmp0_safe_receiver == null) {
      tmp_0 = null;
    } else {
      // Inline function 'kotlin.text.lowercase' call
      // Inline function 'kotlin.js.asDynamic' call
      tmp_0 = tmp0_safe_receiver.toLowerCase();
    }
    if (tmp_0 === $target) {
      tmp = true;
    } else {
      var tmp0 = c.wg();
      var tmp$ret$2;
      $l$block_0: {
        // Inline function 'kotlin.collections.any' call
        var tmp_1;
        if (isInterface(tmp0, Collection)) {
          tmp_1 = tmp0.n();
        } else {
          tmp_1 = false;
        }
        if (tmp_1) {
          tmp$ret$2 = false;
          break $l$block_0;
        }
        var _iterator__ex2g4s = tmp0.i();
        while (_iterator__ex2g4s.j()) {
          var element = _iterator__ex2g4s.k();
          // Inline function 'kotlin.text.lowercase' call
          // Inline function 'kotlin.js.asDynamic' call
          if (element.toLowerCase() === $target) {
            tmp$ret$2 = true;
            break $l$block_0;
          }
        }
        tmp$ret$2 = false;
      }
      tmp = tmp$ret$2;
    }
    return tmp;
  };
}
function Matchers$Matchers$format$lambda(atom) {
  // Inline function 'kotlin.text.uppercase' call
  // Inline function 'kotlin.js.asDynamic' call
  // Inline function 'kotlin.text.trim' call
  var this_0 = atom.vc_1.toUpperCase();
  var target = toString_1(trim(isCharSequence(this_0) ? this_0 : THROW_CCE()));
  var tmp;
  // Inline function 'kotlin.text.isEmpty' call
  if (charSequenceLength(target) === 0) {
    tmp = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().sd_1);
  } else {
    var tmp_0 = Matchers$getInstance();
    tmp = Matchers$ok(tmp_0, Matchers$Matchers$format$lambda$lambda(target));
  }
  return tmp;
}
function Matchers$Matchers$format$lambda$lambda($target) {
  return function (c) {
    return c.xg().j1($target);
  };
}
function Matchers$Matchers$keyword$lambda(atom) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var tmp0 = atom.vc_1.toLowerCase();
  // Inline function 'kotlin.text.replace' call
  var target = Regex$Regex_init_$Create$('\\s+').g8(tmp0, '_');
  var tmp;
  // Inline function 'kotlin.text.isEmpty' call
  if (charSequenceLength(target) === 0) {
    tmp = Matchers$ok(Matchers$getInstance(), Matchers$getInstance().sd_1);
  } else {
    var tmp_0 = Matchers$getInstance();
    tmp = Matchers$ok(tmp_0, Matchers$Matchers$keyword$lambda$lambda(target));
  }
  return tmp;
}
function Matchers$Matchers$keyword$lambda$lambda($target) {
  return function (c) {
    return contains(c.eg().yg(), $target);
  };
}
function Matchers$Matchers$layout$lambda(atom) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  switch (atom.vc_1.toLowerCase()) {
    case 'transform':
    case 'mdfc':
    case 'modal_dfc':
    case 'dfc':
    case 'doublefaced':
    case 'double_faced':
      var tmp = Matchers$getInstance();
      var tmp_0 = Matchers$ok(tmp, Matchers$Matchers$layout$lambda$lambda);
      break;
    case 'normal':
      var tmp_1 = Matchers$getInstance();
      tmp_0 = Matchers$ok(tmp_1, Matchers$Matchers$layout$lambda$lambda_0);
      break;
    default:
      tmp_0 = Matchers$err(Matchers$getInstance(), 'Unknown layout "' + atom.vc_1 + '". Try transform / mdfc / normal.');
      break;
  }
  return tmp_0;
}
function Matchers$Matchers$layout$lambda$lambda(c) {
  return c.zg();
}
function Matchers$Matchers$layout$lambda$lambda_0(c) {
  return !c.zg();
}
function Matchers$Matchers$isMatcher$lambda(atom) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var v = atom.vc_1.toLowerCase();
  var tmp;
  if (v === 'land') {
    var tmp_0 = Matchers$getInstance();
    tmp = Matchers$ok(tmp_0, Matchers$Matchers$isMatcher$lambda$lambda);
  } else {
    if (v === 'creature') {
      var tmp_1 = Matchers$getInstance();
      tmp = Matchers$ok(tmp_1, Matchers$Matchers$isMatcher$lambda$lambda_0);
    } else {
      if (v === 'instant') {
        var tmp_2 = Matchers$getInstance();
        tmp = Matchers$ok(tmp_2, Matchers$Matchers$isMatcher$lambda$lambda_1);
      } else {
        if (v === 'sorcery') {
          var tmp_3 = Matchers$getInstance();
          tmp = Matchers$ok(tmp_3, Matchers$Matchers$isMatcher$lambda$lambda_2);
        } else {
          if (v === 'enchantment') {
            var tmp_4 = Matchers$getInstance();
            tmp = Matchers$ok(tmp_4, Matchers$Matchers$isMatcher$lambda$lambda_3);
          } else {
            if (v === 'artifact') {
              var tmp_5 = Matchers$getInstance();
              tmp = Matchers$ok(tmp_5, Matchers$Matchers$isMatcher$lambda$lambda_4);
            } else {
              if (v === 'planeswalker') {
                var tmp_6 = Matchers$getInstance();
                tmp = Matchers$ok(tmp_6, Matchers$Matchers$isMatcher$lambda$lambda_5);
              } else {
                if (v === 'kindred') {
                  var tmp_7 = Matchers$getInstance();
                  tmp = Matchers$ok(tmp_7, Matchers$Matchers$isMatcher$lambda$lambda_6);
                } else {
                  if (v === 'permanent') {
                    var tmp_8 = Matchers$getInstance();
                    tmp = Matchers$ok(tmp_8, Matchers$Matchers$isMatcher$lambda$lambda_7);
                  } else {
                    if (v === 'spell') {
                      var tmp_9 = Matchers$getInstance();
                      tmp = Matchers$ok(tmp_9, Matchers$Matchers$isMatcher$lambda$lambda_8);
                    } else {
                      if (v === 'legendary') {
                        var tmp_10 = Matchers$getInstance();
                        tmp = Matchers$ok(tmp_10, Matchers$Matchers$isMatcher$lambda$lambda_9);
                      } else {
                        if (v === 'basic') {
                          var tmp_11 = Matchers$getInstance();
                          tmp = Matchers$ok(tmp_11, Matchers$Matchers$isMatcher$lambda$lambda_10);
                        } else {
                          if (v === 'colorless') {
                            var tmp_12 = Matchers$getInstance();
                            tmp = Matchers$ok(tmp_12, Matchers$Matchers$isMatcher$lambda$lambda_11);
                          } else {
                            switch (v) {
                              case 'multicolor':
                              case 'multicolour':
                                var tmp_13 = Matchers$getInstance();
                                tmp = Matchers$ok(tmp_13, Matchers$Matchers$isMatcher$lambda$lambda_12);
                                break;
                              default:
                                switch (v) {
                                  case 'monocolor':
                                  case 'monocolour':
                                  case 'mono':
                                    var tmp_14 = Matchers$getInstance();
                                    tmp = Matchers$ok(tmp_14, Matchers$Matchers$isMatcher$lambda$lambda_13);
                                    break;
                                  default:
                                    switch (v) {
                                      case 'dfc':
                                      case 'mdfc':
                                      case 'transform':
                                      case 'doublefaced':
                                      case 'double_faced':
                                        var tmp_15 = Matchers$getInstance();
                                        tmp = Matchers$ok(tmp_15, Matchers$Matchers$isMatcher$lambda$lambda_14);
                                        break;
                                      default:
                                        if (v === 'vanilla') {
                                          var tmp_16 = Matchers$getInstance();
                                          tmp = Matchers$ok(tmp_16, Matchers$Matchers$isMatcher$lambda$lambda_15);
                                        } else {
                                          switch (v) {
                                            case 'frenchvanilla':
                                            case 'french_vanilla':
                                              var tmp_17 = Matchers$getInstance();
                                              tmp = Matchers$ok(tmp_17, Matchers$Matchers$isMatcher$lambda$lambda_16);
                                              break;
                                            default:
                                              if (v === 'bear') {
                                                var tmp_18 = Matchers$getInstance();
                                                tmp = Matchers$ok(tmp_18, Matchers$Matchers$isMatcher$lambda$lambda_17);
                                              } else {
                                                if (v === 'historic') {
                                                  var tmp_19 = Matchers$getInstance();
                                                  tmp = Matchers$ok(tmp_19, Matchers$Matchers$isMatcher$lambda$lambda_18);
                                                } else {
                                                  // Inline function 'kotlin.collections.contains' call
                                                  // Inline function 'kotlin.collections.containsKey' call
                                                  var this_0 = Matchers$getInstance().je_1;
                                                  if ((isInterface(this_0, KtMap) ? this_0 : THROW_CCE()).n1(v)) {
                                                    tmp = Matchers$err(Matchers$getInstance(), '`is:' + v + '` is not yet supported (' + Matchers$getInstance().je_1.p1(v) + ').');
                                                  } else {
                                                    tmp = Matchers$getInstance().he_1(atom.cd(VOID, VOID, v));
                                                  }
                                                }
                                              }

                                              break;
                                          }
                                        }

                                        break;
                                    }

                                    break;
                                }

                                break;
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
  return tmp;
}
function Matchers$Matchers$isMatcher$lambda$lambda(c) {
  return c.ah().j1('LAND');
}
function Matchers$Matchers$isMatcher$lambda$lambda_0(c) {
  return c.ah().j1('CREATURE');
}
function Matchers$Matchers$isMatcher$lambda$lambda_1(c) {
  return c.ah().j1('INSTANT');
}
function Matchers$Matchers$isMatcher$lambda$lambda_2(c) {
  return c.ah().j1('SORCERY');
}
function Matchers$Matchers$isMatcher$lambda$lambda_3(c) {
  return c.ah().j1('ENCHANTMENT');
}
function Matchers$Matchers$isMatcher$lambda$lambda_4(c) {
  return c.ah().j1('ARTIFACT');
}
function Matchers$Matchers$isMatcher$lambda$lambda_5(c) {
  return c.ah().j1('PLANESWALKER');
}
function Matchers$Matchers$isMatcher$lambda$lambda_6(c) {
  return c.ah().j1('KINDRED');
}
function Matchers$Matchers$isMatcher$lambda$lambda_7(c) {
  return c.ah().j1('CREATURE') || c.ah().j1('LAND') || c.ah().j1('ARTIFACT') || c.ah().j1('ENCHANTMENT') || c.ah().j1('PLANESWALKER');
}
function Matchers$Matchers$isMatcher$lambda$lambda_8(c) {
  return !c.ah().j1('LAND');
}
function Matchers$Matchers$isMatcher$lambda$lambda_9(c) {
  return c.bh().j1('LEGENDARY');
}
function Matchers$Matchers$isMatcher$lambda$lambda_10(c) {
  return c.ch();
}
function Matchers$Matchers$isMatcher$lambda$lambda_11(c) {
  // Inline function 'kotlin.collections.isEmpty' call
  return c.eg().dh().length === 0;
}
function Matchers$Matchers$isMatcher$lambda$lambda_12(c) {
  return c.eg().dh().length >= 2;
}
function Matchers$Matchers$isMatcher$lambda$lambda_13(c) {
  return c.eg().dh().length === 1;
}
function Matchers$Matchers$isMatcher$lambda$lambda_14(c) {
  return c.zg();
}
function Matchers$Matchers$isMatcher$lambda$lambda_15(c) {
  var tmp;
  if (c.ah().j1('CREATURE')) {
    // Inline function 'kotlin.text.isNullOrBlank' call
    var this_0 = c.qg();
    tmp = this_0 == null || isBlank(this_0);
  } else {
    tmp = false;
  }
  return tmp;
}
function Matchers$Matchers$isMatcher$lambda$lambda_16(c) {
  var tmp;
  if (c.ah().j1('CREATURE')) {
    // Inline function 'kotlin.collections.isNotEmpty' call
    tmp = !c.yg().n();
  } else {
    tmp = false;
  }
  return tmp;
}
function Matchers$Matchers$isMatcher$lambda$lambda_17(c) {
  return c.ah().j1('CREATURE') && c.yf() === 2 && Matchers$getInstance().ag(c.zf()) === 2 && Matchers$getInstance().ag(c.bg()) === 2;
}
function Matchers$Matchers$isMatcher$lambda$lambda_18(c) {
  return c.bh().j1('LEGENDARY') || c.ah().j1('ARTIFACT') || c.eh().j1('SAGA');
}
function Matchers$Matchers$mana$lambda(atom) {
  var test = ManaCostMatch$instance.sf(atom.uc_1, atom.vc_1);
  var tmp = Matchers$getInstance();
  return Matchers$ok(tmp, Matchers$Matchers$mana$lambda$lambda(test));
}
function Matchers$Matchers$mana$lambda$lambda($test) {
  return function (c) {
    return $test(c.eg().fh());
  };
}
function Matchers$Matchers$ENTRIES$lambda(it) {
  return it.dh();
}
function Matchers$Matchers$ENTRIES$lambda_0(it) {
  return it.gh();
}
function Matchers$Matchers$ENTRIES$lambda_1(atom) {
  var tmp = ManaCostMatch$instance.mf(atom.vc_1);
  var cost = joinToString_0(tmp, '', VOID, VOID, VOID, VOID, Matchers$Matchers$ENTRIES$lambda$lambda);
  var tmp0_subject = atom.uc_1;
  switch (tmp0_subject.t1_1) {
    case 0:
    case 1:
      var tmp_0 = 'mana cost is ' + cost;
      break;
    case 2:
      tmp_0 = 'mana cost is not ' + cost;
      break;
    case 4:
      tmp_0 = 'mana cost contains ' + cost;
      break;
    case 6:
      tmp_0 = 'mana cost contains ' + cost + ' and more';
      break;
    case 3:
      tmp_0 = 'mana cost is within ' + cost;
      break;
    case 5:
      tmp_0 = 'mana cost is strictly within ' + cost;
      break;
    default:
      throwNoWhenBranchMatchedException(tmp0_subject);
      break;
  }
  return tmp_0;
}
function Matchers$Matchers$ENTRIES$lambda$lambda(it) {
  return '{' + it + '}';
}
function Matchers$Matchers$ENTRIES$lambda_2(atom) {
  var tmp = Matchers$getInstance().de_1;
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var tmp$ret$0 = atom.vc_1.toLowerCase();
  var tmp0_elvis_lhs = tmp.p1(tmp$ret$0);
  var tmp_0;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.text.uppercase' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp_0 = atom.vc_1.toUpperCase();
  } else {
    tmp_0 = tmp0_elvis_lhs;
  }
  var target = tmp_0;
  var tmp_1 = Matchers$symbol(Matchers$getInstance(), atom.uc_1);
  var tmp1_elvis_lhs = Matchers$getInstance().ne_1.p1(target);
  return 'rarity ' + tmp_1 + ' ' + (tmp1_elvis_lhs == null ? atom.vc_1 : tmp1_elvis_lhs);
}
function Matchers$Matchers$ENTRIES$lambda_3(atom) {
  // Inline function 'kotlin.text.trim' call
  var this_0 = atom.vc_1;
  // Inline function 'kotlin.text.uppercase' call
  // Inline function 'kotlin.js.asDynamic' call
  return 'printed in ' + toString_1(trim(isCharSequence(this_0) ? this_0 : THROW_CCE())).toUpperCase();
}
function Matchers$Matchers$ENTRIES$lambda_4(atom) {
  // Inline function 'kotlin.text.trim' call
  var this_0 = atom.vc_1;
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  // Inline function 'kotlin.text.replaceFirstChar' call
  var this_1 = toString_1(trim(isCharSequence(this_0) ? this_0 : THROW_CCE())).toLowerCase();
  var tmp;
  // Inline function 'kotlin.text.isNotEmpty' call
  if (charSequenceLength(this_1) > 0) {
    // Inline function 'kotlin.text.uppercase' call
    var this_2 = charCodeAt(this_1, 0);
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    var tmp$ret$5 = toString(this_2).toUpperCase();
    tmp = toString_1(tmp$ret$5) + substring(this_1, 1);
  } else {
    tmp = this_1;
  }
  return 'legal in ' + tmp;
}
function Matchers$Matchers$ENTRIES$lambda_5(atom) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  return 'has ' + atom.vc_1.toLowerCase();
}
function Matchers$Matchers$ENTRIES$lambda_6(atom) {
  var tmp;
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  if (atom.vc_1.toLowerCase() === 'normal') {
    tmp = 'is single-faced';
  } else {
    tmp = 'is double-faced';
  }
  return tmp;
}
function Matchers$Matchers$ENTRIES$lambda_7(atom) {
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var v = atom.vc_1.toLowerCase();
  var tmp0_elvis_lhs = Matchers$getInstance().me_1.p1(v);
  return tmp0_elvis_lhs == null ? 'has ' + v : tmp0_elvis_lhs;
}
function Matchers$entry$1($aliases, $ops, $description, $build, $explain) {
  this.kh_1 = $build;
  this.lh_1 = $explain;
  this.hh_1 = $aliases;
  this.ih_1 = $ops;
  this.jh_1 = $description;
}
protoOf(Matchers$entry$1).mh = function () {
  return this.hh_1;
};
protoOf(Matchers$entry$1).ue = function () {
  return this.ih_1;
};
protoOf(Matchers$entry$1).nh = function () {
  return this.jh_1;
};
protoOf(Matchers$entry$1).ve = function (atom) {
  return this.kh_1(atom);
};
protoOf(Matchers$entry$1).oh = function (atom) {
  return this.lh_1(atom);
};
function Matchers() {
  Matchers$instance = this;
  this.sd_1 = Matchers$Matchers$ALWAYS_TRUE$lambda;
  this.td_1 = Matchers$Matchers$ALWAYS_FALSE$lambda;
  this.ud_1 = listOf_0([Op$EQ$getInstance(), Op$EXACT$getInstance(), Op$NEQ$getInstance(), Op$LE$getInstance(), Op$GE$getInstance(), Op$LT$getInstance(), Op$GT$getInstance()]);
  this.vd_1 = listOf_0([Op$EQ$getInstance(), Op$EXACT$getInstance(), Op$LE$getInstance(), Op$GE$getInstance(), Op$LT$getInstance(), Op$GT$getInstance()]);
  this.wd_1 = listOf(Op$EQ$getInstance());
  var tmp = to('cmc', new Matchers$NumericField('mana value', Matchers$Matchers$FIELDS$lambda));
  var tmp_0 = to('mv', new Matchers$NumericField('mana value', Matchers$Matchers$FIELDS$lambda_0));
  var tmp_1 = to('manavalue', new Matchers$NumericField('mana value', Matchers$Matchers$FIELDS$lambda_1));
  var tmp_2 = to('pow', new Matchers$NumericField('power', Matchers$Matchers$FIELDS$lambda_2));
  var tmp_3 = to('power', new Matchers$NumericField('power', Matchers$Matchers$FIELDS$lambda_3));
  var tmp_4 = to('tou', new Matchers$NumericField('toughness', Matchers$Matchers$FIELDS$lambda_4));
  var tmp_5 = to('toughness', new Matchers$NumericField('toughness', Matchers$Matchers$FIELDS$lambda_5));
  var tmp_6 = to('loy', new Matchers$NumericField('loyalty', Matchers$Matchers$FIELDS$lambda_6));
  this.xd_1 = mapOf([tmp, tmp_0, tmp_1, tmp_2, tmp_3, tmp_4, tmp_5, tmp_6, to('loyalty', new Matchers$NumericField('loyalty', Matchers$Matchers$FIELDS$lambda_7))]);
  this.yd_1 = 'ims';
  var tmp_7 = listOf_0(['name', 'n']);
  var tmp_8 = Matchers$Matchers$nameMatcher$lambda;
  this.zd_1 = Matchers$entry(this, tmp_7, this.wd_1, 'Card name', tmp_8, Matchers$Matchers$nameMatcher$lambda_0);
  var tmp_9 = listOf_0(['oracle', 'o']);
  var tmp_10 = Matchers$Matchers$oracleMatcher$lambda;
  this.ae_1 = Matchers$entry(this, tmp_9, this.wd_1, 'Rules text', tmp_10, Matchers$Matchers$oracleMatcher$lambda_0);
  var tmp_11 = listOf_0(['type', 't']);
  var tmp_12 = Matchers$Matchers$typeMatcher$lambda;
  this.be_1 = Matchers$entry(this, tmp_11, this.wd_1, 'Type line \u2014 every word must appear', tmp_12, Matchers$Matchers$typeMatcher$lambda_0);
  this.ce_1 = listOf_0(['WHITE', 'BLUE', 'BLACK', 'RED', 'GREEN']);
  this.de_1 = mapOf([to('c', 'COMMON'), to('common', 'COMMON'), to('u', 'UNCOMMON'), to('uncommon', 'UNCOMMON'), to('r', 'RARE'), to('rare', 'RARE'), to('m', 'MYTHIC'), to('mythic', 'MYTHIC'), to('s', 'SPECIAL'), to('special', 'SPECIAL'), to('bonus', 'BONUS')]);
  this.ee_1 = Matchers$Matchers$rarity$lambda;
  this.fe_1 = Matchers$Matchers$set$lambda;
  this.ge_1 = Matchers$Matchers$format$lambda;
  this.he_1 = Matchers$Matchers$keyword$lambda;
  this.ie_1 = Matchers$Matchers$layout$lambda;
  this.je_1 = mapOf([to('reprint', 'print metadata not stamped on the catalog'), to('firstprint', 'print metadata not stamped on the catalog'), to('unique', 'print metadata not stamped on the catalog'), to('hybrid', 'mana-symbol metadata not parsed'), to('phyrexian', 'mana-symbol metadata not parsed'), to('split', 'split-card layout not modelled'), to('flip', 'flip-card layout not modelled'), to('meld', 'meld-card layout not modelled'), to('leveler', 'leveler-card layout not modelled'), to('modal', 'modal-spell metadata not surfaced'), to('party', 'party-tribe metadata not surfaced'), to('outlaw', 'outlaw-supertypes metadata not surfaced'), to('manland', 'land-cycle metadata not surfaced'), to('bikeland', 'land-cycle metadata not surfaced'), to('cycleland', 'land-cycle metadata not surfaced'), to('checkland', 'land-cycle metadata not surfaced'), to('shockland', 'land-cycle metadata not surfaced'), to('fetchland', 'land-cycle metadata not surfaced'), to('painland', 'land-cycle metadata not surfaced'), to('scryland', 'land-cycle metadata not surfaced'), to('fastland', 'land-cycle metadata not surfaced'), to('slowland', 'land-cycle metadata not surfaced'), to('filterland', 'land-cycle metadata not surfaced'), to('gainland', 'land-cycle metadata not surfaced'), to('triland', 'land-cycle metadata not surfaced'), to('triome', 'land-cycle metadata not surfaced'), to('creatureland', 'land-cycle metadata not surfaced'), to('dual', 'land-cycle metadata not surfaced'), to('funny', 'set-style metadata not surfaced'), to('digital', 'print game-mode not surfaced'), to('alchemy', 'print game-mode not surfaced'), to('rebalanced', 'print game-mode not surfaced'), to('promo', 'print metadata not surfaced'), to('spotlight', 'print metadata not surfaced'), to('scryfallpreview', 'print metadata not surfaced'), to('foil', 'physical printing not surfaced'), to('nonfoil', 'physical printing not surfaced'), to('etched', 'physical printing not surfaced'), to('glossy', 'physical printing not surfaced'), to('hires', 'image metadata not surfaced'), to('universesbeyond', 'set-style metadata not surfaced'), to('default', 'print-prefer metadata not surfaced'), to('atypical', 'print-prefer metadata not surfaced'), to('old', 'border metadata not surfaced'), to('new', 'border metadata not surfaced'), to('datestamped', 'print metadata not surfaced'), to('booster', 'set metadata not surfaced'), to('league', 'set metadata not surfaced'), to('buyabox', 'set metadata not surfaced'), to('giftbox', 'set metadata not surfaced'), to('intro_pack', 'set metadata not surfaced'), to('gameday', 'set metadata not surfaced'), to('prerelease', 'set metadata not surfaced'), to('release', 'set metadata not surfaced'), to('fnm', 'set metadata not surfaced'), to('judge_gift', 'set metadata not surfaced'), to('arena_league', 'set metadata not surfaced'), to('player_rewards', 'set metadata not surfaced'), to('media_insert', 'set metadata not surfaced'), to('instore', 'set metadata not surfaced'), to('convention', 'set metadata not surfaced'), to('set_promo', 'set metadata not surfaced'), to('planeswalker_deck', 'set metadata not surfaced'), to('commander', 'ambiguous (use t:legendary with t:creature, t:vehicle or t:spacecraft instead)'), to('brawler', 'format-eligibility metadata not surfaced'), to('companion', 'format-eligibility metadata not surfaced'), to('duelcommander', 'format-eligibility metadata not surfaced'), to('oathbreaker', 'format-eligibility metadata not surfaced'), to('partner', 'format-eligibility metadata not surfaced'), to('gamechanger', 'format-eligibility metadata not surfaced'), to('reserved', 'reserved-list metadata not surfaced'), to('tdfc', 'DFC layout subtype not surfaced (use is:dfc)'), to('meldpart', 'meld-card layout not modelled'), to('meldresult', 'meld-card layout not modelled'), to('newinpauper', 'format-eligibility delta not surfaced')]);
  this.ke_1 = Matchers$Matchers$isMatcher$lambda;
  this.le_1 = Matchers$Matchers$mana$lambda;
  this.me_1 = mapOf([to('land', 'is a land'), to('creature', 'is a creature'), to('instant', 'is an instant'), to('sorcery', 'is a sorcery'), to('enchantment', 'is an enchantment'), to('artifact', 'is an artifact'), to('planeswalker', 'is a planeswalker'), to('kindred', 'is kindred'), to('permanent', 'is a permanent'), to('spell', 'is a spell (not a land)'), to('legendary', 'is legendary'), to('basic', 'is a basic land'), to('colorless', 'colour identity is colourless'), to('multicolor', 'is multicoloured'), to('multicolour', 'is multicoloured'), to('monocolor', 'is a single colour'), to('monocolour', 'is a single colour'), to('mono', 'is a single colour'), to('dfc', 'is double-faced'), to('mdfc', 'is double-faced'), to('transform', 'is double-faced'), to('doublefaced', 'is double-faced'), to('double_faced', 'is double-faced'), to('vanilla', 'is a creature with no rules text'), to('frenchvanilla', 'is a creature with keyword abilities'), to('french_vanilla', 'is a creature with keyword abilities'), to('bear', 'is a 2-mana 2/2 creature'), to('historic', 'is historic')]);
  this.ne_1 = mapOf([to('COMMON', 'common'), to('UNCOMMON', 'uncommon'), to('RARE', 'rare'), to('MYTHIC', 'mythic'), to('SPECIAL', 'special'), to('BONUS', 'bonus')]);
  var tmp_13 = listOf_0(['c', 'color', 'colour', 'id', 'identity']);
  var tmp_14 = Matchers$color(this, tmp_13, 'Colour identity', 'colour identity', true, Matchers$Matchers$ENTRIES$lambda);
  var tmp_15 = listOf('cost');
  var tmp_16 = Matchers$color(this, tmp_15, 'Colours in the mana cost', 'mana cost colour', false, Matchers$Matchers$ENTRIES$lambda_0);
  var tmp_17 = listOf_0(['mana', 'm']);
  var tmp_18 = Matchers$entry(this, tmp_17, this.ud_1, 'Mana cost, e.g. {2}{U}', this.le_1, Matchers$Matchers$ENTRIES$lambda_1);
  var tmp_19 = Matchers$numeric(this, listOf_0(['cmc', 'mv', 'manavalue']), 'Mana value');
  var tmp_20 = Matchers$numeric(this, listOf_0(['pow', 'power']), 'Power');
  var tmp_21 = Matchers$numeric(this, listOf_0(['tou', 'toughness']), 'Toughness');
  var tmp_22 = Matchers$numeric(this, listOf_0(['loy', 'loyalty']), 'Starting loyalty');
  var tmp_23 = listOf_0(['r', 'rarity']);
  var tmp_24 = Matchers$entry(this, tmp_23, this.ud_1, 'Rarity: common, uncommon, rare, mythic', this.ee_1, Matchers$Matchers$ENTRIES$lambda_2);
  var tmp_25 = listOf_0(['s', 'set', 'e', 'edition']);
  var tmp_26 = Matchers$entry(this, tmp_25, this.wd_1, 'Set code, e.g. blb', this.fe_1, Matchers$Matchers$ENTRIES$lambda_3);
  var tmp_27 = listOf_0(['f', 'format', 'legal']);
  var tmp_28 = Matchers$entry(this, tmp_27, this.wd_1, 'Legal in a format, e.g. standard', this.ge_1, Matchers$Matchers$ENTRIES$lambda_4);
  var tmp_29 = listOf_0(['kw', 'keyword']);
  var tmp_30 = Matchers$entry(this, tmp_29, this.wd_1, 'Keyword ability, e.g. flying', this.he_1, Matchers$Matchers$ENTRIES$lambda_5);
  var tmp_31 = listOf('layout');
  var tmp_32 = Matchers$entry(this, tmp_31, this.wd_1, 'Layout: normal or double-faced', this.ie_1, Matchers$Matchers$ENTRIES$lambda_6);
  var tmp_33 = listOf('is');
  this.oe_1 = listOf_0([this.zd_1, this.ae_1, this.be_1, tmp_14, tmp_16, tmp_18, tmp_19, tmp_20, tmp_21, tmp_22, tmp_24, tmp_26, tmp_28, tmp_30, tmp_32, Matchers$entry(this, tmp_33, this.wd_1, 'Shortcuts: land, creature, permanent, legendary, vanilla, dfc, \u2026', this.ke_1, Matchers$Matchers$ENTRIES$lambda_7)]);
  // Inline function 'kotlin.collections.buildMap' call
  // Inline function 'kotlin.collections.buildMapInternal' call
  // Inline function 'kotlin.apply' call
  var this_0 = LinkedHashMap$LinkedHashMap_init_$Create$();
  var _iterator__ex2g4s = Matchers$getInstance().oe_1.i();
  while (_iterator__ex2g4s.j()) {
    var e = _iterator__ex2g4s.k();
    var _iterator__ex2g4s_0 = e.mh().i();
    while (_iterator__ex2g4s_0.j()) {
      var a = _iterator__ex2g4s_0.k();
      this_0.c3(a, e);
    }
  }
  this.pe_1 = this_0.j6();
  // Inline function 'kotlin.collections.flatMap' call
  var tmp0 = this.oe_1;
  // Inline function 'kotlin.collections.flatMapTo' call
  var destination = ArrayList$ArrayList_init_$Create$();
  var _iterator__ex2g4s_1 = tmp0.i();
  while (_iterator__ex2g4s_1.j()) {
    var element = _iterator__ex2g4s_1.k();
    var list = element.mh();
    addAll(destination, list);
  }
  this.qe_1 = sorted(distinct(destination));
}
protoOf(Matchers).ag = function (s) {
  // Inline function 'kotlin.text.isNullOrEmpty' call
  if (s == null || charSequenceLength(s) === 0)
    return null;
  var i = charCodeAt(s, 0) === Char$__init__impl__fq95zl(45) ? 1 : 0;
  var n = 0;
  var start = i;
  $l$loop: while (true) {
    var tmp;
    if (i < s.length) {
      var containsArg = charCodeAt(s, i);
      tmp = Char$__init__impl__fq95zl(48) <= containsArg ? containsArg <= Char$__init__impl__fq95zl(57) : false;
    } else {
      tmp = false;
    }
    if (!tmp) {
      break $l$loop;
    }
    n = imul_0(n, 10) + Char$minus_impl_uffpsb(charCodeAt(s, i), Char$__init__impl__fq95zl(48)) | 0;
    i = i + 1 | 0;
  }
  if (i === start)
    return null;
  return charCodeAt(s, 0) === Char$__init__impl__fq95zl(45) ? -n | 0 : n;
};
protoOf(Matchers).dg = function (atom) {
  if (atom.wc_1) {
    // Inline function 'kotlin.text.filter' call
    var tmp0 = atom.xc_1;
    // Inline function 'kotlin.text.filterTo' call
    var destination = StringBuilder$StringBuilder_init_$Create$_0();
    var inductionVariable = 0;
    var last = charSequenceLength(tmp0);
    if (inductionVariable < last)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var element = charSequenceGet(tmp0, index);
        if (!contains_1('ims', element)) {
          destination.z5(element);
        }
      }
       while (inductionVariable < last);
    var bad = destination.toString();
    // Inline function 'kotlin.text.isNotEmpty' call
    if (charSequenceLength(bad) > 0)
      return to(null, 'Unknown regex flag "' + toString(first_1(bad)) + '" \u2014 use i, m or s.');
    // Inline function 'kotlin.text.ifEmpty' call
    var this_0 = atom.xc_1;
    var tmp;
    // Inline function 'kotlin.text.isEmpty' call
    if (charSequenceLength(this_0) === 0) {
      tmp = 'i';
    } else {
      tmp = this_0;
    }
    var flags = tmp;
    var tmp_0;
    try {
      tmp_0 = to(compileQueryRegex(atom.vc_1, flags), null);
    } catch ($p) {
      var tmp_1;
      if ($p instanceof IllegalArgumentException) {
        var e = $p;
        tmp_1 = to(null, 'Invalid regex: ' + e.message + '.');
      } else {
        throw $p;
      }
      tmp_0 = tmp_1;
    }
    return tmp_0;
  }
  // Inline function 'kotlin.text.lowercase' call
  // Inline function 'kotlin.js.asDynamic' call
  var needle = atom.vc_1.toLowerCase();
  if (atom.yc_1) {
    return to(Matchers$Matchers$textTest$lambda(needle), null);
  }
  return to(Matchers$Matchers$textTest$lambda_0(needle), null);
};
protoOf(Matchers).re = function (unknown) {
  var best = null;
  var bestDist = 2147483647;
  var _iterator__ex2g4s = this.qe_1.i();
  while (_iterator__ex2g4s.j()) {
    var k = _iterator__ex2g4s.k();
    var d = Matchers$levenshtein(this, unknown, k);
    if (d < bestDist) {
      bestDist = d;
      best = k;
    }
  }
  return bestDist <= 2 ? best : null;
};
var Parser$NodeKind$static_init_state;
function Parser$NodeKind$static_init() {
  var state = Parser$NodeKind$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(Parser$NodeKind);
  }
  Parser$NodeKind$static_init_state = 0;
  try {
    Parser$NodeKind$AND$instance = new Parser$NodeKind('AND', 0);
    Parser$NodeKind$OR$instance = new Parser$NodeKind('OR', 1);
  } catch ($p) {
    var reason = $p;
    Parser$NodeKind$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
var Parser$NodeKind$AND$instance;
var Parser$NodeKind$OR$instance;
function Parser$NodeKind$AND$getInstance() {
  Parser$NodeKind$static_init();
  return Parser$NodeKind$AND$instance;
}
function Parser$NodeKind$OR$getInstance() {
  Parser$NodeKind$static_init();
  return Parser$NodeKind$OR$instance;
}
var Parser$instance;
function Parser$ParseAst(ast, errors) {
  this.ph_1 = ast;
  this.qh_1 = errors;
}
protoOf(Parser$ParseAst).toString = function () {
  return 'ParseAst(' + 'ast=' + toString_0(this.ph_1) + ', ' + 'errors=' + toString_1(this.qh_1) + ')';
};
protoOf(Parser$ParseAst).hashCode = function () {
  var result = this.ph_1 == null ? 0 : hashCode_0(this.ph_1);
  result = imul_0(result, 31) + hashCode_0(this.qh_1) | 0;
  return result;
};
protoOf(Parser$ParseAst).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Parser$ParseAst))
    return false;
  if (!equals(this.ph_1, other.ph_1))
    return false;
  if (!equals(this.qh_1, other.qh_1))
    return false;
  return true;
};
function Parser$State(tokens) {
  this.rh_1 = tokens;
  this.sh_1 = 0;
  this.th_1 = ArrayList$ArrayList_init_$Create$();
}
function Parser$parseOr($this, state) {
  var left = Parser$parseAnd($this, state);
  $l$loop_0: while (state.sh_1 < state.rh_1.l()) {
    var tok = state.rh_1.m(state.sh_1);
    if (!equals(tok.xb_1, TokenKind$Or$instance))
      break $l$loop_0;
    state.sh_1 = state.sh_1 + 1 | 0;
    var right = Parser$parseAnd($this, state);
    if (right == null) {
      var tmp0 = state.th_1;
      // Inline function 'kotlin.collections.plusAssign' call
      var element = new ParseError('Expected expression after `or`.', tok.yb_1);
      tmp0.h(element);
      break $l$loop_0;
    }
    left = left == null ? right : Parser$combine($this, Parser$NodeKind$OR$getInstance(), left, right);
  }
  return left;
}
function Parser$parseAnd($this, state) {
  var left = Parser$parseNot($this, state);
  $l$loop_0: while (state.sh_1 < state.rh_1.l()) {
    var tok = state.rh_1.m(state.sh_1);
    if (equals(tok.xb_1, TokenKind$Or$instance) || equals(tok.xb_1, TokenKind$RParen$instance))
      break $l$loop_0;
    if (equals(tok.xb_1, TokenKind$And$instance)) {
      state.sh_1 = state.sh_1 + 1 | 0;
    }
    var right = Parser$parseNot($this, state);
    if (right == null) {
      if (equals(tok.xb_1, TokenKind$And$instance)) {
        var tmp0 = state.th_1;
        // Inline function 'kotlin.collections.plusAssign' call
        var element = new ParseError('Expected expression after `and`.', tok.yb_1);
        tmp0.h(element);
      }
      break $l$loop_0;
    }
    left = left == null ? right : Parser$combine($this, Parser$NodeKind$AND$getInstance(), left, right);
  }
  return left;
}
function Parser$parseNot($this, state) {
  if (state.sh_1 >= state.rh_1.l())
    return null;
  var tok = state.rh_1.m(state.sh_1);
  if (equals(tok.xb_1, TokenKind$Not$instance)) {
    state.sh_1 = state.sh_1 + 1 | 0;
    var child = Parser$parseAtom($this, state);
    if (child == null) {
      var tmp0 = state.th_1;
      // Inline function 'kotlin.collections.plusAssign' call
      var element = new ParseError('Expected expression after `not`.', tok.yb_1);
      tmp0.h(element);
      return null;
    }
    return new NotNode(child, new Span(tok.yb_1.rb_1, child.jc().sb_1));
  }
  return Parser$parseAtom($this, state);
}
function Parser$parseAtom($this, state) {
  if (state.sh_1 >= state.rh_1.l())
    return null;
  var tok = state.rh_1.m(state.sh_1);
  if (equals(tok.xb_1, TokenKind$LParen$instance)) {
    state.sh_1 = state.sh_1 + 1 | 0;
    var inner = Parser$parseOr($this, state);
    if (state.sh_1 < state.rh_1.l() && equals(state.rh_1.m(state.sh_1).xb_1, TokenKind$RParen$instance)) {
      var rparen = state.rh_1.m(state.sh_1);
      state.sh_1 = state.sh_1 + 1 | 0;
      if (inner == null) {
        var tmp0 = state.th_1;
        // Inline function 'kotlin.collections.plusAssign' call
        var element = new ParseError('Empty group `()`.', new Span(tok.yb_1.rb_1, rparen.yb_1.sb_1));
        tmp0.h(element);
        return null;
      }
      return Parser$withSpan($this, inner, new Span(tok.yb_1.rb_1, rparen.yb_1.sb_1));
    }
    var tmp0_0 = state.th_1;
    // Inline function 'kotlin.collections.plusAssign' call
    var element_0 = new ParseError('Unmatched `(`.', tok.yb_1);
    tmp0_0.h(element_0);
    return inner;
  }
  if (equals(tok.xb_1, TokenKind$RParen$instance))
    return null;
  if (equals(tok.xb_1, TokenKind$Or$instance) || equals(tok.xb_1, TokenKind$And$instance) || equals(tok.xb_1, TokenKind$Not$instance))
    return null;
  state.sh_1 = state.sh_1 + 1 | 0;
  var atom = new AtomNode(tok.ac_1, tok.bc_1, tok.cc_1, tok.dc_1, tok.ec_1, tok.fc_1, tok.yb_1, tok.gc_1);
  return tok.zb_1 ? new NotNode(atom, tok.yb_1) : atom;
}
function Parser$NodeKind(name, ordinal) {
  Enum.call(this, name, ordinal);
}
function Parser$combine($this, kind, left, right) {
  var span = new Span(left.jc().rb_1, right.jc().sb_1);
  var children = ArrayList$ArrayList_init_$Create$();
  var tmp;
  if (kind.equals(Parser$NodeKind$AND$getInstance())) {
    tmp = left instanceof AndNode;
  } else {
    tmp = false;
  }
  if (tmp) {
    // Inline function 'kotlin.collections.plusAssign' call
    var elements = left.hc_1;
    addAll(children, elements);
  } else {
    var tmp_0;
    if (kind.equals(Parser$NodeKind$OR$getInstance())) {
      tmp_0 = left instanceof OrNode;
    } else {
      tmp_0 = false;
    }
    if (tmp_0) {
      // Inline function 'kotlin.collections.plusAssign' call
      var elements_0 = left.mc_1;
      addAll(children, elements_0);
    } else {
      // Inline function 'kotlin.collections.plusAssign' call
      children.h(left);
    }
  }
  var tmp_1;
  if (kind.equals(Parser$NodeKind$AND$getInstance())) {
    tmp_1 = right instanceof AndNode;
  } else {
    tmp_1 = false;
  }
  if (tmp_1) {
    // Inline function 'kotlin.collections.plusAssign' call
    var elements_1 = right.hc_1;
    addAll(children, elements_1);
  } else {
    var tmp_2;
    if (kind.equals(Parser$NodeKind$OR$getInstance())) {
      tmp_2 = right instanceof OrNode;
    } else {
      tmp_2 = false;
    }
    if (tmp_2) {
      // Inline function 'kotlin.collections.plusAssign' call
      var elements_2 = right.mc_1;
      addAll(children, elements_2);
    } else {
      // Inline function 'kotlin.collections.plusAssign' call
      children.h(right);
    }
  }
  switch (kind.t1_1) {
    case 0:
      var tmp_3 = new AndNode(children, span);
      break;
    case 1:
      tmp_3 = new OrNode(children, span);
      break;
    default:
      throwNoWhenBranchMatchedException(kind);
      break;
  }
  return tmp_3;
}
function Parser$withSpan($this, $receiver, span) {
  var tmp;
  if ($receiver instanceof AndNode) {
    tmp = $receiver.lc(VOID, span);
  } else {
    if ($receiver instanceof OrNode) {
      tmp = $receiver.oc(VOID, span);
    } else {
      if ($receiver instanceof NotNode) {
        tmp = $receiver.sc(VOID, span);
      } else {
        if ($receiver instanceof AtomNode) {
          tmp = $receiver.cd(VOID, VOID, VOID, VOID, VOID, VOID, span);
        } else {
          throwNoWhenBranchMatchedException($receiver);
        }
      }
    }
  }
  return tmp;
}
function Parser() {
}
protoOf(Parser).uh = function (query) {
  var tokens = Lexer$getInstance().jf(query);
  if (tokens.n())
    return new Parser$ParseAst(null, emptyList());
  var state = new Parser$State(tokens);
  var node = Parser$parseOr(this, state);
  if (state.sh_1 < tokens.l()) {
    var tok = tokens.m(state.sh_1);
    var tmp0 = state.th_1;
    // Inline function 'kotlin.collections.plusAssign' call
    var element = new ParseError(equals(tok.xb_1, TokenKind$RParen$instance) ? 'Unmatched `)`.' : 'Unexpected token.', tok.yb_1);
    tmp0.h(element);
  }
  return new Parser$ParseAst(node, state.th_1);
};
protoOf(Parser).vh = function (query) {
  var _iterator__ex2g4s = Lexer$getInstance().jf(query).i();
  while (_iterator__ex2g4s.j()) {
    var tok = _iterator__ex2g4s.k();
    var tmp0_subject = tok.xb_1;
    if (equals(tmp0_subject, TokenKind$LParen$instance) || equals(tmp0_subject, TokenKind$RParen$instance) || (equals(tmp0_subject, TokenKind$Or$instance) || equals(tmp0_subject, TokenKind$Not$instance)))
      return true;
  }
  return false;
};
function SearchCard() {
}
function SearchView(card) {
  this.fg_1 = card;
  this.gg_1 = null;
  this.hg_1 = null;
  this.ig_1 = null;
  this.jg_1 = null;
  this.kg_1 = null;
  this.lg_1 = null;
  this.mg_1 = null;
  this.ng_1 = null;
  this.og_1 = null;
}
protoOf(SearchView).pg = function () {
  var tmp0_elvis_lhs = this.gg_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = plus(listOfNotNull([this.fg_1.wf(), this.fg_1.vf()]), this.fg_1.xf());
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.i();
    while (_iterator__ex2g4s.j()) {
      var item = _iterator__ex2g4s.k();
      // Inline function 'kotlin.text.lowercase' call
      // Inline function 'kotlin.js.asDynamic' call
      var tmp$ret$2 = item.toLowerCase();
      destination.h(tmp$ret$2);
    }
    // Inline function 'kotlin.collections.toTypedArray' call
    // Inline function 'kotlin.also' call
    var this_1 = copyToArray(destination);
    this.gg_1 = this_1;
    tmp = this_1;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(SearchView).qg = function () {
  var tmp0_elvis_lhs = this.hg_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    var tmp1_safe_receiver = this.fg_1.qg();
    var tmp_0;
    if (tmp1_safe_receiver == null) {
      tmp_0 = null;
    } else {
      // Inline function 'kotlin.text.lowercase' call
      // Inline function 'kotlin.js.asDynamic' call
      tmp_0 = tmp1_safe_receiver.toLowerCase();
    }
    var tmp2_elvis_lhs = tmp_0;
    // Inline function 'kotlin.also' call
    var this_0 = tmp2_elvis_lhs == null ? '' : tmp2_elvis_lhs;
    this.hg_1 = this_0;
    tmp = this_0;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(SearchView).rg = function () {
  var tmp0_elvis_lhs = this.ig_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = plus(plus(this.fg_1.ah(), this.fg_1.bh()), this.fg_1.eh());
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.i();
    while (_iterator__ex2g4s.j()) {
      var item = _iterator__ex2g4s.k();
      // Inline function 'kotlin.text.lowercase' call
      // Inline function 'kotlin.js.asDynamic' call
      var tmp$ret$2 = item.toLowerCase();
      destination.h(tmp$ret$2);
    }
    // Inline function 'kotlin.collections.toTypedArray' call
    // Inline function 'kotlin.also' call
    var this_1 = copyToArray(destination);
    this.ig_1 = this_1;
    tmp = this_1;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(SearchView).yg = function () {
  var tmp0_elvis_lhs = this.jg_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = this.fg_1.yg();
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.i();
    while (_iterator__ex2g4s.j()) {
      var item = _iterator__ex2g4s.k();
      // Inline function 'kotlin.text.lowercase' call
      // Inline function 'kotlin.js.asDynamic' call
      var tmp$ret$2 = item.toLowerCase();
      destination.h(tmp$ret$2);
    }
    // Inline function 'kotlin.collections.toTypedArray' call
    // Inline function 'kotlin.also' call
    var this_1 = copyToArray(destination);
    this.jg_1 = this_1;
    tmp = this_1;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(SearchView).dh = function () {
  var tmp0_elvis_lhs = this.kg_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.collections.toTypedArray' call
    var this_0 = this.fg_1.dh();
    // Inline function 'kotlin.also' call
    var this_1 = copyToArray(this_0);
    this.kg_1 = this_1;
    tmp = this_1;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(SearchView).gh = function () {
  var tmp0_elvis_lhs = this.lg_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.collections.toTypedArray' call
    var this_0 = this.fg_1.gh();
    // Inline function 'kotlin.also' call
    var this_1 = copyToArray(this_0);
    this.lg_1 = this_1;
    tmp = this_1;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(SearchView).fh = function () {
  var tmp0_elvis_lhs = this.mg_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.collections.toTypedArray' call
    var this_0 = sorted(ManaCostMatch$instance.nf(this.fg_1.wh()));
    // Inline function 'kotlin.also' call
    var this_1 = copyToArray(this_0);
    this.mg_1 = this_1;
    tmp = this_1;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(SearchView).sg = function () {
  var tmp0_elvis_lhs = this.ng_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.also' call
    var this_0 = ManaCostMatch$instance.qf(this.fh());
    this.ng_1 = this_0;
    tmp = this_0;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
protoOf(SearchView).tg = function () {
  var tmp0_elvis_lhs = this.og_1;
  var tmp;
  if (tmp0_elvis_lhs == null) {
    // Inline function 'kotlin.also' call
    var this_0 = ManaCostMatch$instance.pf(this.fg_1.dh());
    this.og_1 = this_0;
    tmp = this_0;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  return tmp;
};
var SearchQuery$Companion$instance;
function SearchQuery$Companion$getInstance() {
  SearchQuery$static_init();
  return SearchQuery$Companion$instance;
}
function SearchQuery$Companion$findSetFilter($this, root) {
  // Inline function 'kotlin.apply' call
  var this_0 = ArrayDeque$ArrayDeque_init_$Create$();
  this_0.h(root);
  var stack = this_0;
  $l$loop: while (true) {
    // Inline function 'kotlin.collections.isNotEmpty' call
    if (!!stack.n()) {
      break $l$loop;
    }
    var node = stack.u9();
    if (node instanceof AtomNode) {
      if (!node.wc_1 && (node.tc_1 === 's' || node.tc_1 === 'set') && (node.uc_1.equals(Op$EQ$getInstance()) || node.uc_1.equals(Op$EXACT$getInstance()))) {
        // Inline function 'kotlin.text.trim' call
        var this_1 = node.vc_1;
        // Inline function 'kotlin.text.uppercase' call
        // Inline function 'kotlin.js.asDynamic' call
        // Inline function 'kotlin.takeIf' call
        var this_2 = toString_1(trim(isCharSequence(this_1) ? this_1 : THROW_CCE())).toUpperCase();
        var tmp;
        // Inline function 'kotlin.text.isNotEmpty' call
        if (charSequenceLength(this_2) > 0) {
          tmp = this_2;
        } else {
          tmp = null;
        }
        var tmp0_safe_receiver = tmp;
        if (tmp0_safe_receiver == null)
          null;
        else {
          // Inline function 'kotlin.let' call
          return tmp0_safe_receiver;
        }
      }
    } else {
      if (node instanceof AndNode)
        stack.r(node.hc_1);
      else {
        var tmp_0;
        if (node instanceof OrNode) {
          tmp_0 = true;
        } else {
          tmp_0 = node instanceof NotNode;
        }
        if (!tmp_0) {
          throwNoWhenBranchMatchedException(node);
        }
      }
    }
  }
  return null;
}
function SearchQuery$Companion$nameConstraint($this, node) {
  var tmp;
  if (node instanceof AtomNode) {
    tmp = SearchQuery$Companion$isNameAtom($this, node) ? Matchers$getInstance().dg(node).z9_1 : null;
  } else {
    if (node instanceof NotNode) {
      tmp = null;
    } else {
      if (node instanceof AndNode) {
        // Inline function 'kotlin.collections.mapNotNull' call
        var tmp0 = node.hc_1;
        // Inline function 'kotlin.collections.mapNotNullTo' call
        var destination = ArrayList$ArrayList_init_$Create$();
        // Inline function 'kotlin.collections.forEach' call
        var _iterator__ex2g4s = tmp0.i();
        while (_iterator__ex2g4s.j()) {
          var element = _iterator__ex2g4s.k();
          var tmp0_safe_receiver = SearchQuery$Companion$nameConstraint($this, element);
          if (tmp0_safe_receiver == null)
            null;
          else {
            // Inline function 'kotlin.let' call
            destination.h(tmp0_safe_receiver);
          }
        }
        var tests = destination;
        var tmp_0;
        if (tests.n()) {
          tmp_0 = null;
        } else {
          tmp_0 = SearchQuery$Companion$SearchQuery$Companion$nameConstraint$lambda(tests);
        }
        tmp = tmp_0;
      } else {
        if (node instanceof OrNode) {
          // Inline function 'kotlin.collections.map' call
          var this_0 = node.mc_1;
          // Inline function 'kotlin.collections.mapTo' call
          var destination_0 = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
          var _iterator__ex2g4s_0 = this_0.i();
          while (_iterator__ex2g4s_0.j()) {
            var item = _iterator__ex2g4s_0.k();
            var tmp$ret$9 = SearchQuery$Companion$nameConstraint($this, item);
            destination_0.h(tmp$ret$9);
          }
          var tests_0 = destination_0;
          var tmp_1;
          var tmp$ret$10;
          $l$block_0: {
            // Inline function 'kotlin.collections.any' call
            var tmp_2;
            if (isInterface(tests_0, Collection)) {
              tmp_2 = tests_0.n();
            } else {
              tmp_2 = false;
            }
            if (tmp_2) {
              tmp$ret$10 = false;
              break $l$block_0;
            }
            var _iterator__ex2g4s_1 = tests_0.i();
            while (_iterator__ex2g4s_1.j()) {
              var element_0 = _iterator__ex2g4s_1.k();
              if (element_0 == null) {
                tmp$ret$10 = true;
                break $l$block_0;
              }
            }
            tmp$ret$10 = false;
          }
          if (tmp$ret$10) {
            tmp_1 = null;
          } else {
            tmp_1 = SearchQuery$Companion$SearchQuery$Companion$nameConstraint$lambda_0(tests_0);
          }
          tmp = tmp_1;
        } else {
          throwNoWhenBranchMatchedException(node);
        }
      }
    }
  }
  return tmp;
}
function SearchQuery$Companion$isNameAtom($this, atom) {
  return atom.tc_1 == null || ((atom.tc_1 === 'name' || atom.tc_1 === 'n') && (atom.uc_1.equals(Op$EQ$getInstance()) || atom.uc_1.equals(Op$EXACT$getInstance())));
}
function SearchQuery$Companion$explain($this, node, parent) {
  var tmp;
  if (node instanceof AtomNode) {
    var tmp_0 = Matchers$getInstance().pe_1;
    var tmp1_elvis_lhs = node.tc_1;
    tmp = getValue(tmp_0, tmp1_elvis_lhs == null ? 'name' : tmp1_elvis_lhs).oh(node);
  } else {
    if (node instanceof NotNode) {
      tmp = 'not (' + SearchQuery$Companion$explain($this, node.pc_1, node) + ')';
    } else {
      if (node instanceof AndNode) {
        // Inline function 'kotlin.let' call
        var it = joinToString_0(node.hc_1, ' and ', VOID, VOID, VOID, VOID, SearchQuery$Companion$SearchQuery$Companion$explain$lambda(node));
        var tmp_1;
        var tmp_2;
        if (parent instanceof AndNode) {
          tmp_2 = true;
        } else {
          tmp_2 = parent instanceof OrNode;
        }
        if (tmp_2) {
          tmp_1 = '(' + it + ')';
        } else {
          tmp_1 = it;
        }
        tmp = tmp_1;
      } else {
        if (node instanceof OrNode) {
          // Inline function 'kotlin.let' call
          var it_0 = joinToString_0(node.mc_1, ' or ', VOID, VOID, VOID, VOID, SearchQuery$Companion$SearchQuery$Companion$explain$lambda_0(node));
          var tmp_3;
          var tmp_4;
          if (parent instanceof AndNode) {
            tmp_4 = true;
          } else {
            tmp_4 = parent instanceof OrNode;
          }
          if (tmp_4) {
            tmp_3 = '(' + it_0 + ')';
          } else {
            tmp_3 = it_0;
          }
          tmp = tmp_3;
        } else {
          throwNoWhenBranchMatchedException(node);
        }
      }
    }
  }
  return tmp;
}
function SearchQuery$Companion$SearchQuery$Companion$EMPTY$lambda(it) {
  return true;
}
function SearchQuery$Companion$SearchQuery$Companion$nameConstraint$lambda($tests) {
  return function (s) {
    var tmp0 = $tests;
    var tmp$ret$0;
    $l$block_0: {
      // Inline function 'kotlin.collections.all' call
      var tmp;
      if (isInterface(tmp0, Collection)) {
        tmp = tmp0.n();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = true;
        break $l$block_0;
      }
      var _iterator__ex2g4s = tmp0.i();
      while (_iterator__ex2g4s.j()) {
        var element = _iterator__ex2g4s.k();
        if (!element(s)) {
          tmp$ret$0 = false;
          break $l$block_0;
        }
      }
      tmp$ret$0 = true;
    }
    return tmp$ret$0;
  };
}
function SearchQuery$Companion$SearchQuery$Companion$nameConstraint$lambda_0($tests) {
  return function (s) {
    var tmp0 = $tests;
    var tmp$ret$0;
    $l$block_0: {
      // Inline function 'kotlin.collections.any' call
      var tmp;
      if (isInterface(tmp0, Collection)) {
        tmp = tmp0.n();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = false;
        break $l$block_0;
      }
      var _iterator__ex2g4s = tmp0.i();
      while (_iterator__ex2g4s.j()) {
        var element = _iterator__ex2g4s.k();
        if (ensureNotNull(element)(s)) {
          tmp$ret$0 = true;
          break $l$block_0;
        }
      }
      tmp$ret$0 = false;
    }
    return tmp$ret$0;
  };
}
function SearchQuery$Companion$SearchQuery$Companion$explain$lambda($node) {
  return function (it) {
    return SearchQuery$Companion$explain(SearchQuery$Companion$getInstance(), it, $node);
  };
}
function SearchQuery$Companion$SearchQuery$Companion$explain$lambda_0($node) {
  return function (it) {
    return SearchQuery$Companion$explain(SearchQuery$Companion$getInstance(), it, $node);
  };
}
var SearchQuery$static_init_state;
function SearchQuery$static_init() {
  var state = SearchQuery$static_init_state;
  if (!state)
    return Unit$instance;
  if (state === 2) {
    staticInitializationFailureWithClassName(SearchQuery);
  }
  SearchQuery$static_init_state = 0;
  try {
    if (SearchQuery$Companion$instance == null)
      new SearchQuery$Companion();
  } catch ($p) {
    var reason = $p;
    SearchQuery$static_init_state = 2;
    staticInitializationFailure(reason);
  }
}
function SearchQuery$_get_nameTest__49g7hu($this) {
  var tmp0 = $this.ei_1;
  var tmp = KProperty1;
  // Inline function 'kotlin.getValue' call
  getPropertyCallableRef('nameTest', 1, tmp, SearchQuery$SearchQuery$_get_nameTest_$ref_gqnfp(), null);
  return tmp0.m1();
}
function SearchQuery$Companion() {
  SearchQuery$Companion$instance = this;
  var tmp = emptyList();
  this.fi_1 = new SearchQuery('', null, tmp, SearchQuery$Companion$SearchQuery$Companion$EMPTY$lambda);
}
protoOf(SearchQuery$Companion).gi = function (query) {
  if (isBlank(query))
    return this.fi_1;
  var parsed = Parser$instance.uh(query);
  var compiled = Evaluator$getInstance().ze(parsed.ph_1);
  return new SearchQuery(query, parsed.ph_1, plus(parsed.qh_1, compiled.rd_1), compiled.qd_1);
};
function SearchQuery$SearchQuery$isAdvanced$delegate$lambda(this$0) {
  return function () {
    return Parser$instance.vh(this$0.xh_1);
  };
}
function SearchQuery$SearchQuery$_get_isAdvanced_$ref_26x1g6() {
  return constructCallableReference(function (p0) {
    return p0.hi();
  }, 1, 0, 0);
}
function SearchQuery$SearchQuery$setFilter$delegate$lambda(this$0) {
  return function () {
    var tmp0_safe_receiver = this$0.yh_1;
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.let' call
      var receiver = SearchQuery$Companion$getInstance();
      tmp = SearchQuery$Companion$findSetFilter(receiver, tmp0_safe_receiver);
    }
    return tmp;
  };
}
function SearchQuery$SearchQuery$_get_setFilter_$ref_jdaz9a() {
  return constructCallableReference(function (p0) {
    return p0.ii();
  }, 1, 0, 1);
}
function SearchQuery$SearchQuery$explanation$delegate$lambda(this$0) {
  return function () {
    var tmp;
    var tmp_0;
    if (this$0.yh_1 == null) {
      tmp_0 = true;
    } else {
      // Inline function 'kotlin.collections.isNotEmpty' call
      tmp_0 = !this$0.zh_1.n();
    }
    if (tmp_0) {
      tmp = null;
    } else {
      tmp = SearchQuery$Companion$explain(SearchQuery$Companion$getInstance(), this$0.yh_1, null);
    }
    return tmp;
  };
}
function SearchQuery$SearchQuery$_get_explanation_$ref_lb14ox() {
  return constructCallableReference(function (p0) {
    return p0.ji();
  }, 1, 0, 2);
}
function SearchQuery$SearchQuery$nameTest$delegate$lambda(this$0) {
  return function () {
    var tmp0_safe_receiver = this$0.yh_1;
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.let' call
      var receiver = SearchQuery$Companion$getInstance();
      tmp = SearchQuery$Companion$nameConstraint(receiver, tmp0_safe_receiver);
    }
    return tmp;
  };
}
function SearchQuery$SearchQuery$_get_nameTest_$ref_gqnfp() {
  return constructCallableReference(function (p0) {
    return SearchQuery$_get_nameTest__49g7hu(p0);
  }, 1, 0, 3);
}
function SearchQuery(text, ast, errors, predicate) {
  SearchQuery$Companion$getInstance();
  SearchQuery$static_init();
  this.xh_1 = text;
  this.yh_1 = ast;
  this.zh_1 = errors;
  this.ai_1 = predicate;
  this.bi_1 = lazy(SearchQuery$SearchQuery$isAdvanced$delegate$lambda(this));
  this.ci_1 = lazy(SearchQuery$SearchQuery$setFilter$delegate$lambda(this));
  this.di_1 = lazy(SearchQuery$SearchQuery$explanation$delegate$lambda(this));
  this.ei_1 = lazy(SearchQuery$SearchQuery$nameTest$delegate$lambda(this));
}
protoOf(SearchQuery).ki = function (card) {
  return this.ai_1(card);
};
protoOf(SearchQuery).li = function () {
  return this.yh_1 == null;
};
protoOf(SearchQuery).hi = function () {
  var tmp0 = this.bi_1;
  var tmp = KProperty1;
  // Inline function 'kotlin.getValue' call
  getPropertyCallableRef('isAdvanced', 1, tmp, SearchQuery$SearchQuery$_get_isAdvanced_$ref_26x1g6(), null);
  return tmp0.m1();
};
protoOf(SearchQuery).ii = function () {
  var tmp0 = this.ci_1;
  var tmp = KProperty1;
  // Inline function 'kotlin.getValue' call
  getPropertyCallableRef('setFilter', 1, tmp, SearchQuery$SearchQuery$_get_setFilter_$ref_jdaz9a(), null);
  return tmp0.m1();
};
protoOf(SearchQuery).ji = function () {
  var tmp0 = this.di_1;
  var tmp = KProperty1;
  // Inline function 'kotlin.getValue' call
  getPropertyCallableRef('explanation', 1, tmp, SearchQuery$SearchQuery$_get_explanation_$ref_lb14ox(), null);
  return tmp0.m1();
};
protoOf(SearchQuery).mi = function () {
  var root = this.yh_1;
  var tmp;
  if (root == null) {
    tmp = emptyList();
  } else {
    if (root instanceof AndNode) {
      // Inline function 'kotlin.collections.map' call
      var this_0 = root.hc_1;
      // Inline function 'kotlin.collections.mapTo' call
      var destination = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
      var _iterator__ex2g4s = this_0.i();
      while (_iterator__ex2g4s.j()) {
        var item = _iterator__ex2g4s.k();
        var tmp$ret$2 = item.jc();
        destination.h(tmp$ret$2);
      }
      tmp = destination;
    } else {
      if (root instanceof OrNode) {
        tmp = emptyList();
      } else {
        tmp = listOf(root.jc());
      }
    }
  }
  return tmp;
};
protoOf(SearchQuery).ni = function () {
  return !(this.yh_1 instanceof OrNode);
};
protoOf(SearchQuery).oi = function () {
  return !(SearchQuery$_get_nameTest__49g7hu(this) == null);
};
protoOf(SearchQuery).pi = function (card) {
  var tmp0_elvis_lhs = SearchQuery$_get_nameTest__49g7hu(this);
  var tmp;
  if (tmp0_elvis_lhs == null) {
    return null;
  } else {
    tmp = tmp0_elvis_lhs;
  }
  var test = tmp;
  var tmp_0;
  if (card.xf().n() || test(card.wf())) {
    tmp_0 = true;
  } else {
    var tmp1_safe_receiver = card.vf();
    var tmp_1;
    if (tmp1_safe_receiver == null) {
      tmp_1 = null;
    } else {
      // Inline function 'kotlin.let' call
      tmp_1 = test(tmp1_safe_receiver);
    }
    tmp_0 = tmp_1 === true;
  }
  if (tmp_0)
    return null;
  var tmp0 = card.xf();
  var tmp$ret$1;
  $l$block: {
    // Inline function 'kotlin.collections.firstOrNull' call
    var _iterator__ex2g4s = tmp0.i();
    while (_iterator__ex2g4s.j()) {
      var element = _iterator__ex2g4s.k();
      if (test(element)) {
        tmp$ret$1 = element;
        break $l$block;
      }
    }
    tmp$ret$1 = null;
  }
  return tmp$ret$1;
};
function compileQueryRegex(pattern, flags) {
  var tmp;
  try {
    tmp = new RegExp(pattern, flags);
  } catch ($p) {
    if ($p instanceof Error) {
      var e = $p;
      var tmp0_elvis_lhs = e.message;
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_1(tmp0_elvis_lhs == null ? 'invalid pattern' : tmp0_elvis_lhs, e);
    } else {
      throw $p;
    }
  }
  var compiled = tmp;
  return compileQueryRegex$lambda(compiled);
}
function containsText(_this__u8e3s4, needle) {
  // Inline function 'kotlin.js.asDynamic' call
  // Inline function 'kotlin.js.unsafeCast' call
  return _this__u8e3s4.indexOf(needle) >= 0;
}
function compileQueryRegex$lambda($compiled) {
  return function (input) {
    // Inline function 'kotlin.js.unsafeCast' call
    return $compiled.test(input);
  };
}
function get_adapters() {
  _init_properties_WebSearch_kt__m35l1y();
  return adapters;
}
var adapters;
function compileQuery(query) {
  _init_properties_WebSearch_kt__m35l1y();
  return new CompiledQuery(SearchQuery$Companion$getInstance().gi(query));
}
function isAdvancedQuery(query) {
  _init_properties_WebSearch_kt__m35l1y();
  return Parser$instance.vh(query);
}
function searchKeys() {
  _init_properties_WebSearch_kt__m35l1y();
  // Inline function 'kotlin.collections.map' call
  var this_0 = distinct(Matchers$getInstance().pe_1.q1());
  // Inline function 'kotlin.collections.mapTo' call
  var destination = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
  var _iterator__ex2g4s = this_0.i();
  while (_iterator__ex2g4s.j()) {
    var item = _iterator__ex2g4s.k();
    // Inline function 'kotlin.collections.toTypedArray' call
    var this_1 = item.mh();
    var tmp = copyToArray(this_1);
    // Inline function 'kotlin.collections.map' call
    var this_2 = item.ue();
    // Inline function 'kotlin.collections.mapTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_2, 10));
    var _iterator__ex2g4s_0 = this_2.i();
    while (_iterator__ex2g4s_0.j()) {
      var item_0 = _iterator__ex2g4s_0.k();
      var tmp$ret$6 = item_0.wb_1;
      destination_0.h(tmp$ret$6);
    }
    // Inline function 'kotlin.collections.toTypedArray' call
    var tmp$ret$7 = copyToArray(destination_0);
    var tmp$ret$2 = new SearchKey(tmp, tmp$ret$7, item.nh());
    destination.h(tmp$ret$2);
  }
  // Inline function 'kotlin.collections.toTypedArray' call
  return copyToArray(destination);
}
function SearchKey(aliases, ops, description) {
  this.aliases = aliases;
  this.ops = ops;
  this.description = description;
}
protoOf(SearchKey).mh = function () {
  return this.aliases;
};
protoOf(SearchKey).ue = function () {
  return this.ops;
};
protoOf(SearchKey).nh = function () {
  return this.description;
};
function CompiledQuery(query) {
  this.qi_1 = query;
  // Inline function 'kotlin.collections.map' call
  var this_0 = this.qi_1.zh_1;
  // Inline function 'kotlin.collections.mapTo' call
  var destination = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(this_0, 10));
  var _iterator__ex2g4s = this_0.i();
  while (_iterator__ex2g4s.j()) {
    var item = _iterator__ex2g4s.k();
    var tmp0_safe_receiver = item.gd_1;
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.let' call
      tmp = new QueryFix(tmp0_safe_receiver.hd_1.rb_1, tmp0_safe_receiver.hd_1.sb_1, tmp0_safe_receiver.id_1);
    }
    var tmp$ret$2 = new QueryError(item.dd_1, item.ed_1.rb_1, item.ed_1.sb_1, item.fd_1, tmp);
    destination.h(tmp$ret$2);
  }
  // Inline function 'kotlin.collections.toTypedArray' call
  this.errors = copyToArray(destination);
}
protoOf(CompiledQuery).ri = function () {
  return this.errors;
};
protoOf(CompiledQuery).li = function () {
  return this.qi_1.li();
};
protoOf(CompiledQuery).hi = function () {
  return this.qi_1.hi();
};
protoOf(CompiledQuery).ii = function () {
  return this.qi_1.ii();
};
protoOf(CompiledQuery).ji = function () {
  return this.qi_1.ji();
};
protoOf(CompiledQuery).oi = function () {
  return this.qi_1.oi();
};
protoOf(CompiledQuery).ni = function () {
  return this.qi_1.ni();
};
protoOf(CompiledQuery).si = function () {
  // Inline function 'kotlin.collections.flatMap' call
  var tmp0 = this.qi_1.mi();
  // Inline function 'kotlin.collections.flatMapTo' call
  var destination = ArrayList$ArrayList_init_$Create$();
  var _iterator__ex2g4s = tmp0.i();
  while (_iterator__ex2g4s.j()) {
    var element = _iterator__ex2g4s.k();
    var list = listOf_0([element.rb_1, element.sb_1]);
    addAll(destination, list);
  }
  return toIntArray(destination);
};
protoOf(CompiledQuery).matches = function (card) {
  return this.qi_1.ki(adapt(card));
};
protoOf(CompiledQuery).matchedPrintedName = function (card) {
  return this.qi_1.pi(adapt(card));
};
function QueryError(message, start, end, suggestion, fix) {
  this.message = message;
  this.start = start;
  this.end = end;
  this.suggestion = suggestion;
  this.fix = fix;
}
protoOf(QueryError).e = function () {
  return this.message;
};
protoOf(QueryError).m8 = function () {
  return this.start;
};
protoOf(QueryError).ti = function () {
  return this.end;
};
protoOf(QueryError).ui = function () {
  return this.suggestion;
};
protoOf(QueryError).vi = function () {
  return this.fix;
};
function QueryFix(start, end, text) {
  this.start = start;
  this.end = end;
  this.text = text;
}
protoOf(QueryFix).m8 = function () {
  return this.start;
};
protoOf(QueryFix).ti = function () {
  return this.end;
};
protoOf(QueryFix).wi = function () {
  return this.text;
};
function adapt(card) {
  _init_properties_WebSearch_kt__m35l1y();
  var cached = get_adapters().get(card);
  if (cached != null) {
    // Inline function 'kotlin.js.unsafeCast' call
    return cached;
  }
  var adapted = new JsSearchCard(card);
  get_adapters().set(card, adapted);
  return adapted;
}
function JsSearchCard(o) {
  // Inline function 'kotlin.js.unsafeCast' call
  this.xi_1 = o.name;
  // Inline function 'kotlin.js.unsafeCast' call
  var tmp0_elvis_lhs = o.manaCost;
  this.yi_1 = tmp0_elvis_lhs == null ? '' : tmp0_elvis_lhs;
  // Inline function 'kotlin.js.unsafeCast' call
  var tmp0_elvis_lhs_0 = o.cmc;
  this.zi_1 = tmp0_elvis_lhs_0 == null ? 0 : tmp0_elvis_lhs_0;
  this.aj_1 = strings(o.colors);
  this.bj_1 = strings(o.colorIdentity);
  this.cj_1 = strings(o.cardTypes);
  this.dj_1 = strings(o.supertypes);
  this.ej_1 = strings(o.subtypes);
  this.fj_1 = o.basicLand == true;
  // Inline function 'kotlin.js.unsafeCast' call
  var tmp0_elvis_lhs_1 = o.rarity;
  this.gj_1 = tmp0_elvis_lhs_1 == null ? '' : tmp0_elvis_lhs_1;
  // Inline function 'kotlin.js.unsafeCast' call
  this.hj_1 = o.setCode;
  // Inline function 'kotlin.js.unsafeCast' call
  this.ij_1 = o.collectorNumber;
  // Inline function 'kotlin.js.unsafeCast' call
  this.jj_1 = o.oracleText;
  // Inline function 'kotlin.js.unsafeCast' call
  this.kj_1 = o.power;
  // Inline function 'kotlin.js.unsafeCast' call
  this.lj_1 = o.toughness;
  // Inline function 'kotlin.js.unsafeCast' call
  this.mj_1 = o.loyalty;
  this.nj_1 = strings(o.keywords);
  this.oj_1 = strings(o.legalFormats);
  this.pj_1 = o.isDoubleFaced == true;
  // Inline function 'kotlin.js.unsafeCast' call
  this.qj_1 = o.backFaceName;
  this.rj_1 = strings(o.printingSetCodes);
  // Inline function 'kotlin.js.unsafeCast' call
  var tmp0_safe_receiver = o.printedNamePrintings;
  var tmp;
  if (tmp0_safe_receiver == null) {
    tmp = null;
  } else {
    // Inline function 'kotlin.collections.map' call
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$_0(tmp0_safe_receiver.length);
    var inductionVariable = 0;
    var last = tmp0_safe_receiver.length;
    while (inductionVariable < last) {
      var item = tmp0_safe_receiver[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      // Inline function 'kotlin.js.unsafeCast' call
      var tmp$ret$14 = item.name;
      destination.h(tmp$ret$14);
    }
    tmp = destination;
  }
  var tmp1_elvis_lhs = tmp;
  this.sj_1 = tmp1_elvis_lhs == null ? emptyList() : tmp1_elvis_lhs;
  this.tj_1 = new SearchView(this);
}
protoOf(JsSearchCard).wf = function () {
  return this.xi_1;
};
protoOf(JsSearchCard).wh = function () {
  return this.yi_1;
};
protoOf(JsSearchCard).yf = function () {
  return this.zi_1;
};
protoOf(JsSearchCard).gh = function () {
  return this.aj_1;
};
protoOf(JsSearchCard).dh = function () {
  return this.bj_1;
};
protoOf(JsSearchCard).ah = function () {
  return this.cj_1;
};
protoOf(JsSearchCard).bh = function () {
  return this.dj_1;
};
protoOf(JsSearchCard).eh = function () {
  return this.ej_1;
};
protoOf(JsSearchCard).ch = function () {
  return this.fj_1;
};
protoOf(JsSearchCard).ug = function () {
  return this.gj_1;
};
protoOf(JsSearchCard).vg = function () {
  return this.hj_1;
};
protoOf(JsSearchCard).qg = function () {
  return this.jj_1;
};
protoOf(JsSearchCard).zf = function () {
  return this.kj_1;
};
protoOf(JsSearchCard).bg = function () {
  return this.lj_1;
};
protoOf(JsSearchCard).cg = function () {
  return this.mj_1;
};
protoOf(JsSearchCard).yg = function () {
  return this.nj_1;
};
protoOf(JsSearchCard).xg = function () {
  return this.oj_1;
};
protoOf(JsSearchCard).zg = function () {
  return this.pj_1;
};
protoOf(JsSearchCard).vf = function () {
  return this.qj_1;
};
protoOf(JsSearchCard).wg = function () {
  return this.rj_1;
};
protoOf(JsSearchCard).xf = function () {
  return this.sj_1;
};
protoOf(JsSearchCard).eg = function () {
  return this.tj_1;
};
function strings(value) {
  _init_properties_WebSearch_kt__m35l1y();
  // Inline function 'kotlin.js.unsafeCast' call
  var tmp1_elvis_lhs = value == null ? null : asList(value);
  return tmp1_elvis_lhs == null ? emptyList() : tmp1_elvis_lhs;
}
var properties_initialized_WebSearch_kt_dfwgj8;
function _init_properties_WebSearch_kt__m35l1y() {
  var state = properties_initialized_WebSearch_kt_dfwgj8;
  if (!state)
    return Unit$instance;
  if (state === 2)
    staticInitializationFailureWithClassName();
  properties_initialized_WebSearch_kt_dfwgj8 = 0;
  try {
    adapters = new WeakMap();
  } catch ($p) {
    var reason = $p;
    properties_initialized_WebSearch_kt_dfwgj8 = 2;
    staticInitializationFailure(reason);
  }
}
//region block: post-declaration
protoOf(InternalHashMap).f4 = containsAllEntries;
defineProp(protoOf(CompiledQuery), 'isEmpty', protoOf(CompiledQuery).li);
defineProp(protoOf(CompiledQuery), 'isAdvanced', protoOf(CompiledQuery).hi);
defineProp(protoOf(CompiledQuery), 'setFilter', protoOf(CompiledQuery).ii);
defineProp(protoOf(CompiledQuery), 'explanation', protoOf(CompiledQuery).ji);
defineProp(protoOf(CompiledQuery), 'constrainsName', protoOf(CompiledQuery).oi);
defineProp(protoOf(CompiledQuery), 'isConjunction', protoOf(CompiledQuery).ni);
defineProp(protoOf(CompiledQuery), 'topLevelTermSpans', protoOf(CompiledQuery).si);
//endregion
//region block: init
Char$static_init_state = 1;
Enum$Companion$instance = new Enum$Companion();
Long$static_init_state = 1;
properties_initialized_bitUtils_kt_i2bo3e = 1;
properties_initialized_reflectRuntime_kt_inkhwd = 1;
Unit$instance = new Unit();
ArrayList$static_init_state = 1;
_stableSortingIsSupported = null;
InternalHashMap$Companion$instance = new InternalHashMap$Companion();
properties_initialized_primitives_kt_jle18u = 1;
Regex$static_init_state = 1;
_no_name_provided_$static_init_state_6m2dco = 1;
properties_initialized_stringJs_kt_nta8o4 = 1;
AbstractList$Companion$instance = new AbstractList$Companion();
AbstractMap$Companion$instance = new AbstractMap$Companion();
AbstractSet$Companion$instance = new AbstractSet$Companion();
ArrayDeque$static_init_state = 1;
EmptyIterator$instance = new EmptyIterator();
EmptySequence$instance = new EmptySequence();
NaturalOrderComparator$instance = new NaturalOrderComparator();
IntRange$static_init_state = 1;
IntProgression$Companion$instance = new IntProgression$Companion();
UNINITIALIZED_VALUE$instance = new UNINITIALIZED_VALUE();
Op$static_init_state = 1;
TokenKind$LParen$instance = new TokenKind$LParen();
TokenKind$RParen$instance = new TokenKind$RParen();
TokenKind$Or$instance = new TokenKind$Or();
TokenKind$And$instance = new TokenKind$And();
TokenKind$Not$instance = new TokenKind$Not();
TokenKind$Term$instance = new TokenKind$Term();
ColorSugar$ColorParse$Colorless$instance = new ColorSugar$ColorParse$Colorless();
ColorSugar$ColorParse$Multi$instance = new ColorSugar$ColorParse$Multi();
ColorSugar$ColorParse$Mono$instance = new ColorSugar$ColorParse$Mono();
ManaCostMatch$instance = new ManaCostMatch();
Parser$NodeKind$static_init_state = 1;
Parser$instance = new Parser();
SearchQuery$static_init_state = 1;
properties_initialized_WebSearch_kt_dfwgj8 = 1;
//endregion
//region block: eager init
ToStringTable = makeToStringTable();
VOID = void 0;
//endregion
//region block: exports
export {
  compileQuery as compileQuery,
  isAdvancedQuery as isAdvancedQuery,
  searchKeys as searchKeys,
  SearchKey as SearchKey,
  CompiledQuery as CompiledQuery,
  QueryError as QueryError,
  QueryFix as QueryFix,
};
//endregion
