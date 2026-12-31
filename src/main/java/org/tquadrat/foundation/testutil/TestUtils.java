/*
 * ============================================================================
 * Copyright © 2002-2026 by Thomas Thrien.
 * All Rights Reserved.
 * ============================================================================
 *
 * Licensed to the public under the agreements of the GNU Lesser General Public
 * License, version 3.0 (the "License"). You may obtain a copy of the License at
 *
 *      http://www.gnu.org/licenses/lgpl.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package org.tquadrat.foundation.testutil;

import static java.lang.String.format;
import static java.lang.Thread.getAllStackTraces;
import static java.lang.reflect.AccessibleObject.setAccessible;
import static java.lang.reflect.Modifier.isStatic;
import static java.lang.reflect.Modifier.isTransient;
import static java.util.Arrays.asList;
import static java.util.Arrays.deepToString;
import static java.util.Collections.emptySet;
import static java.util.Objects.deepEquals;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apiguardian.api.API.Status.STABLE;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import org.apiguardian.api.API;

/**
 *  <p>{@summary Some methods that are useful in the context of testing.}</p>
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: TestUtils.java 1365 2026-12-30 22:55:51Z tquadrat $
 *  @since 0.1.0
 *
 *  @UMLGraph.link
 */
@SuppressWarnings( {"UtilityClass", "UtilityClassCanBeEnum", "MethodCanBeVariableArityMethod", "UseOfObsoleteDateTimeApi", "ClassNamePrefixedWithPackageName"} )
@API( status = STABLE, since = "0.0.5" )
public final class TestUtils
{
        /*-----------*\
    ====** Constants **========================================================
        \*-----------*/
    /**
     *  <p>{@summary The system property for the code of country for the
     *  current user: {@value}.}</p>
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final String PROPERTY_USER_COUNTRY = "user.country";

        /*------------*\
    ====** Attributes **=======================================================
        \*------------*/
    /**
     *  <p>{@summary The flag that tracks the assertion on/off status for this
     *  package.}</p>
     */
    private static boolean m_AssertionOn;

        /*------------------------*\
    ====** Static Initialisations **===========================================
        \*------------------------*/
    /**
     *  <p>{@summary The empty string.}</p>
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final String EMPTY_STRING = "";

    /**
     *  <p>{@summary An empty array of
     *  {@link String}
     *  instances.}</p>
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final String [] EMPTY_String_ARRAY = new String [0];

    /**
     *  <p>{@summary A String containing the sequence &quot;null&quot;.}</p>
     */
    /*
     * The cast is required because if omitted, String.valueOf( char [] ) would
     * be called. This in turn would cause an unwanted NullPointerException.
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final String NULL_STRING = String.valueOf( (Object) null );

    static
    {
        //---* Determine the assertion status *--------------------------------
        m_AssertionOn = false;
        /*
         * As the JUnit tests will always be executed with the flag
         * "-ea" (assertions enabled), this code sequence is not tested in all
         * branches.
         */
        //noinspection AssertWithSideEffects,PointlessBooleanExpression,NestedAssignment
        assert (m_AssertionOn = true) == true : "Assertion is switched off";
    }

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary {@noInstance}}</p>
     */
    private TestUtils() { /* Just exists */ }

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  <p>{@summary Returns all threads that are currently alive.}</p>
     *
     *  @return The living threads.
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final Collection<Thread> getLiveThreads()
    {
        final var retValue = getAllStackTraces().keySet();

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  getLiveThreads()

    /**
     *  <p>{@summary Checks whether JDK assertion is currently activated,
     *  meaning that the program was started with the command line flags
     *  {@code -ea} or {@code -enableassertions}.} If assertions are activated
     *  for some selected packages only and {@code org.tquadrat.test} is not
     *  amongst these, or {@code org.tquadrat.test} is explicitly disabled with
     *  {@code -da} or {@code -disableassertions}, this method will return
     *  {@false}. But even it may return {@true}, it is possible that
     *  assertions are still not activated for some (other) packages.</p>
     *
     *  @return {@true} if assertions are activated for the
     *      package {@code org.tquadrat.foundation.test} and hopefully also for
     *      any other package, {@false} otherwise.
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final boolean isAssertionOn() { return m_AssertionOn; }

    /**
     *  <p>{@summary Tests if the given String is {@null} or the empty
     *  String.}</p>
     *
     *  @param  input   The String to test.
     *  @return {@true} if the given String reference is
     *      {@null} or the empty String.
     *
     *  @since 0.1.0
     */
    @API( status = STABLE, since = "0.1.0" )
    public static final boolean isEmpty( final CharSequence input ) { return isNull( input ) || input.isEmpty(); }

    /**
     *  <p>{@summary Tests if the given String is {@null}, the empty String, or
     *  just containing whitespace.}</p>
     *
     *  @param  input   The String to test.
     *  @return {@true} if the given String reference is not
     *      {@null} and not the empty String.
     *
     *  @see String#isBlank()
     *
     *  @since 0.1.0
     */
    @API( status = STABLE, since = "0.1.0" )
    public static final boolean isEmptyOrBlank( final CharSequence input )
    {
        final var retValue = isNull( input ) || input.toString().isBlank();

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  isEmptyOrBlank()

    /**
     *  <p>{@summary Tests if the given String is not {@null} and not the empty
     *  String.}</p>
     *
     *  @param  input   The String to test.
     *  @return {@true} if the given String reference is not
     *      {@null} and not the empty String.
     *
     *  @since 0.1.0
     */
    @API( status = STABLE, since = "0.1.0" )
    public static final boolean isNotEmpty( final CharSequence input ) { return nonNull( input ) && !input.isEmpty(); }

    /**
     *  <p>{@summary Tests if the given String is not {@null}, not the empty
     *  String, and that it contains other characters than just
     *  whitespace.}</p>
     *
     *  @param  input   The String to test.
     *  @return {@true} if the given String reference is not
     *      {@null} and not the empty String, and it contains other
     *      characters than just whitespace.
     *
     *  @see String#isBlank()
     *
     *  @since 0.1.0
     */
    @API( status = STABLE, since = "0.1.0" )
    public static final boolean isNotEmptyOrBlank( final CharSequence input )
    {
        final var retValue = nonNull( input ) && !input.toString().isBlank();

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  isNotEmptyOrBlank()

    /**
     *  <p>{@summary This method uses reflection to determine if the two objects
     *  are equal.}</p>
     *  <p>It uses
     *  {@link java.lang.reflect.AccessibleObject#setAccessible(boolean)}
     *  to gain access to private fields. This means that it will throw a
     *  security exception if run under a security manager, if the permissions
     *  are not set up correctly. It is also not as efficient as testing
     *  explicitly.</p>
     *  <p>Transient members will be not be tested, as they are likely derived
     *  fields, and not part of the value of the object instance.</p>
     *  <p>Static fields will not be tested. Superclass fields will be
     *  included.</p>
     *
     *  @param  lhs <code>this</code> object.
     *  @param  rhs The other object
     *  @return {@true} if the two objects have tested to be equal,
     *      {@false} otherwise.
     *
     *  @author Apache Software Foundation
     *  @author Steve Downey - steve.downey@netfolio.com
     *  @author Gary Gregory
     *  @author Pete Gieser
     *  @author Arun Mammen Thomas
     *  @modified Thomas Thrien - thomas.thrien@tquadrat.org
     */
    @SuppressWarnings( "BooleanMethodNameMustStartWithQuestion" )
    @API( status = STABLE, since = "0.0.5" )
    public static final boolean reflectionEquals( final Object lhs, final Object rhs )
    {
        return reflectionEquals( lhs, rhs, false, null, null );
    }   //  reflectionEquals()

    /**
     *  <p>{@summary This method uses reflection to determine if the two given
     *  objects are equal.}</p>
     *  <p>It uses
     *  {@link java.lang.reflect.AccessibleObject#setAccessible(boolean)}
     *  to gain access to private fields. This means that it will throw a
     *  security exception if run under a security manager and the permissions
     *  are not set up correctly. It is also not as efficient as testing
     *  explicitly.</p>
     *  <p>Transient members will be not be tested, as they are likely derived
     *  fields, and not part of the value of the object instance.</p>
     *  <p>Static fields will not be tested. Superclass fields will be
     *  included.</p>
     *
     *  @param  lhs <code>this</code> object.
     *  @param  rhs The other object
     *  @param  excludeFields   A
     *      {@link Collection}
     *      of String field names to exclude from testing.
     *  @return {@true} if the two objects have tested equals,
     *      {@false} otherwise.
     *
     *  @author Apache Software Foundation
     *  @author Steve Downey - steve.downey@netfolio.com
     *  @author Gary Gregory
     *  @author Pete Gieser
     *  @author Arun Mammen Thomas
     *  @modified Thomas Thrien - thomas.thrien@tquadrat.org
     */
    @SuppressWarnings( "BooleanMethodNameMustStartWithQuestion" )
    @API( status = STABLE, since = "0.0.5" )
    public static final boolean reflectionEquals( final Object lhs, final Object rhs, final Collection<String> excludeFields )
    {
        return reflectionEquals( lhs, rhs, requireNonNullArgument( excludeFields, "excludeFields" ).toArray( EMPTY_String_ARRAY ) );
    }   //  reflectionEquals()

    /**
     *  <p>{@summary This method uses reflection to determine if the two given
     *  objects are equal.}</p>
     *  <p>It uses
     *  {@link java.lang.reflect.AccessibleObject#setAccessible(boolean)}
     *  to gain access to private fields. This means that it will throw a
     *  security exception if run under a security manager, if the permissions
     *  are not set up correctly. It is also not as efficient as testing
     *  explicitly.</p>
     *  <p>Transient members will be not be tested, as they are likely derived
     *  fields, and not part of the value of the object instance.</p>
     *  <p>Static fields will not be tested. Superclass fields will be
     *  included.</p>
     *
     *  @param  lhs <code>this</code> object.
     *  @param  rhs The other object
     *  @param  excludeFields   An array of String field names to exclude from
     *      testing; may be {@null}.
     *  @return {@true} if the two objects have tested equals,
     *      {@false} otherwise.
     *
     *  @author Apache Software Foundation
     *  @author Steve Downey - steve.downey@netfolio.com
     *  @author Gary Gregory
     *  @author Pete Gieser
     *  @author Arun Mammen Thomas
     *  @modified Thomas Thrien - thomas.thrien@tquadrat.org
     */
    @SuppressWarnings( "BooleanMethodNameMustStartWithQuestion" )
    @API( status = STABLE, since = "0.0.5" )
    public static final boolean reflectionEquals( final Object lhs, final Object rhs, final String [] excludeFields )
    {
        return reflectionEquals( lhs, rhs, false, null, excludeFields );
    }   //  reflectionEquals()

    /**
     *  <p>{@summary This method uses reflection to determine if the two given
     *  objects are equal.}</p>
     *  <p>It uses
     *  {@link java.lang.reflect.AccessibleObject#setAccessible(boolean)}
     *  to gain access to private fields. This means that it will throw a
     *  security exception if run under a security manager, if the permissions
     *  are not set up correctly. It is also not as efficient as testing
     *  explicitly.</p>
     *  <p>If the <code>testTransients</code> parameter is set to
     *  {@true}, transient members will be tested, otherwise they are
     *  ignored, as they are likely derived fields, and not part of the value
     *  of the object instance.</p>
     *  <p>Static fields will not be tested. Superclass fields will be
     *  included.</p>
     *
     *  @param  lhs <code>this</code> object.
     *  @param  rhs The other object
     *  @param  testTransients  {@true} whether to include transient
     *      fields, {@false} otherwise.
     *  @return {@true} if the two objects have tested equals,
     *      {@false} otherwise.
     *
     *  @author Apache Software Foundation
     *  @author Steve Downey - steve.downey@netfolio.com
     *  @author Gary Gregory
     *  @author Pete Gieser
     *  @author Arun Mammen Thomas
     *  @modified Thomas Thrien - thomas.thrien@tquadrat.org
     */
    @SuppressWarnings( "BooleanMethodNameMustStartWithQuestion" )
    @API( status = STABLE, since = "0.0.5" )
    public static final boolean reflectionEquals( final Object lhs, final Object rhs, final boolean testTransients )
    {
        return reflectionEquals( lhs, rhs, testTransients, null, null );
    }   //  reflectionEquals()

    /**
     *  <p>{@summary This method uses reflection to determine if the two given
     *  objects are equal.}</p>
     *  <p>It uses
     *  {@link java.lang.reflect.AccessibleObject#setAccessible(boolean)}
     *  to gain access to private fields. This means that it will throw a
     *  security exception if run under a security manager, if the permissions
     *  are not set up correctly. It is also not as efficient as testing
     *  explicitly.</p>
     *  <p>If the <code>testTransients</code> parameter is set to
     *  {@true}, transient members will be tested, otherwise they are
     *  ignored, as they are likely derived fields, and not part of the value
     *  of the object instance.</p>
     *  <p>Static fields will not be tested. Superclass fields will be
     *  appended up to and including the specified superclass. A {@null}
     *  superclass is treated as
     *  {@link java.lang.Object}.</p>
     *
     *  @param  lhs <code>this</code> object.
     *  @param  rhs The other object
     *  @param  testTransients  {@true} whether to include transient
     *      fields, {@false} otherwise.
     *  @param  reflectUpToClass    The superclass to reflect up to
     *      (inclusive), may be {@null}
     *  @return {@true} if the two objects have tested equals,
     *      {@false} otherwise.
     *
     *  @author Apache Software Foundation
     *  @author Steve Downey - steve.downey@netfolio.com
     *  @author Gary Gregory
     *  @author Pete Gieser
     *  @author Arun Mammen Thomas
     *  @modified Thomas Thrien - thomas.thrien@tquadrat.org
     */
    @SuppressWarnings( "BooleanMethodNameMustStartWithQuestion" )
    @API( status = STABLE, since = "0.0.5" )
    public static final boolean reflectionEquals( final Object lhs, final Object rhs, final boolean testTransients, final Class<?> reflectUpToClass )
    {
        return reflectionEquals( lhs, rhs, testTransients, reflectUpToClass, null );
    }   //  reflectionEquals()

    /**
     *  <p>{@summary This method uses reflection to determine if the two given
     *  objects are equal.}</p>
     *  <p>It uses
     *  {@link java.lang.reflect.AccessibleObject#setAccessible(boolean)}
     *  to gain access to private fields. This means that it will throw a
     *  security exception if run under a security manager, if the permissions
     *  are not set up correctly. It is also not as efficient as testing
     *  explicitly.</p>
     *  <p>If the <code>testTransients</code> parameter is set to
     *  {@true}, transient members will be tested, otherwise they are
     *  ignored, as they are likely derived fields, and not part of the value
     *  of the object instance.</p>
     *  <p>Static fields will not be tested. Superclass fields will be
     *  appended up to and including the specified superclass. A {@null}
     *  superclass is treated as
     *  {@link java.lang.Object}.</p>
     *
     *  @param  lhs <code>this</code> object.
     *  @param  rhs The other object
     *  @param  testTransients  {@true} whether to include transient
     *      fields, {@false} otherwise.
     *  @param  reflectUpToClass    The superclass to reflect up to
     *      (inclusive), may be {@null}
     *  @param  excludeFields   An array of String field names to exclude from
     *      testing; may be {@null}.
     *  @return {@true} if the two objects have tested equals,
     *      {@false} otherwise.
     *
     *  @author Apache Software Foundation
     *  @author Steve Downey - steve.downey@netfolio.com
     *  @author Gary Gregory
     *  @author Pete Gieser
     *  @author Arun Mammen Thomas
     *  @modified Thomas Thrien - thomas.thrien@tquadrat.org
     */
    @SuppressWarnings( {"BooleanMethodNameMustStartWithQuestion", "OverlyComplexMethod"} )
    @API( status = STABLE, since = "0.0.5" )
    public static final boolean reflectionEquals( final Object lhs, final Object rhs, final boolean testTransients, final Class<?> reflectUpToClass, final String [] excludeFields )
    {
        var retValue = lhs == rhs;
        if( !retValue && nonNull( lhs ) && nonNull( rhs ) )
        {
            /*
             * Find the leaf class since there may be transients in the leaf
             * class or in classes between the leaf and root. If we are not
             * testing transients or a subclass has no ivars, then a subclass
             * can test equals to a superclass.
             */
            final var lhsClass = lhs.getClass();
            final var rhsClass = rhs.getClass();
            Class<?> testClass = null;
            if( lhsClass.isInstance( rhs ) )
            {
                testClass = lhsClass;
                if( !rhsClass.isInstance( lhs ) )
                {
                    //---* rhsClass is a subclass of lhsClass *----------------
                    testClass = rhsClass;
                }
            }
            else if( rhsClass.isInstance( lhs ) )
            {
                testClass = rhsClass;
                if( !lhsClass.isInstance( rhs ) )
                {
                    //---* lhsClass is a subclass of rhsClass *----------------
                    testClass = lhsClass;
                }
            }

            if( nonNull( testClass ) )
            {
                //---* The two classes are related *---------------------------
                final Set<String> excluded = nonNull( excludeFields ) ? new HashSet<>( asList( excludeFields ) ) : emptySet();
                try
                {
                    retValue = testReflective( lhs, rhs, testClass, testTransients, excluded );
                    while( retValue && nonNull( testClass.getSuperclass() ) && (testClass != reflectUpToClass) )
                    {
                        testClass = testClass.getSuperclass();
                        retValue = testReflective( lhs, rhs, testClass, testTransients, excluded );
                    }
                }
                catch( final IllegalArgumentException _ )
                {
                    /*
                     * In this case, we tried to test a subclass vs. a
                     * superclass and the subclass has ivars or the ivars are
                     * transient, and we are testing transients.
                     * If a subclass has ivars that we are trying to test them,
                     * we get an exception, and we know that the objects are not
                     * equal.
                     */
                    retValue = false;
                }
            }
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  reflectionEquals()

    /**
     *  <p>{@summary Checks if the given value {@code a} is {@null} and throws
     *  a
     *  {@link NullPointerException}
     *  if it is {@null}; calls
     *  {@link java.util.Objects#requireNonNull(Object)}
     *  internally.}</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  a   The value to check.
     *  @return The value if it is not {@null}.
     *  @throws NullPointerException   {@code a} is {@null}.
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final <T> T requireNonNull( final T a ) { return java.util.Objects.requireNonNull( a ); }

    /**
     *  <p>{@summary Checks if the given value {@code a} is {@null} and throws
     *  a
     *  {@link NullPointerException}
     *  with the specified message if it is {@null}.} Calls
     *  {@link Objects#requireNonNull(Object, String)}
     *  internally.</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  a   The value to check.
     *  @param  message The message that is set to the thrown exception.
     *  @return The value if it is not {@null}.
     *  @throws NullPointerException   {@code a} is {@null}.
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final <T> T requireNonNull( final T a, final String message ) { return java.util.Objects.requireNonNull( a, message ); }

    /**
     *  <p>{@summary Checks if the given argument {@code a} is {@null} and
     *  throws a
     *  {@link NullPointerException}
     *  if it is {@null}.}</p>
     *
     *  @param  <T> The type of the argument to check.
     *  @param  a   The argument to check.
     *  @param  name    The name of the argument; this is used for the error
     *      message.
     *  @return The argument if it is not {@null}.
     *  @throws IllegalArgumentException    {@code name} is empty.
     *  @throws NullPointerException   {@code name} or {@code a} is
     *      {@null}.
     */
    @SuppressWarnings( "ProhibitedExceptionThrown" )
    @API( status = STABLE, since = "0.0.5" )
    public static final <T> T requireNonNullArgument( final T a, final String name )
    {
        if( isNull( name) )
        {
            throw new NullPointerException( "name is null" );
        }
        else if( name.isEmpty() )
        {
            throw new IllegalArgumentException( "name is empty" );
        }
        if( isNull( a ) )
        {
            throw new NullPointerException( format( "Argument '%s' is null", name ) );
        }

        //---* Done *----------------------------------------------------------
        return a;
    }   //  requireNonNullArgument()

    /**
     *  <p>{@summary Checks if the given argument {@code a} is {@null} or empty
     *  and throws a
     *  {@link NullPointerException}
     *  if it is {@null}, or a
     *  {@link IllegalArgumentException}
     *  if it is empty.}</p>
     *  <p>Only Strings, arrays,
     *  {@link Collection}s, and
     *  {@link Map}s
     *  will be checked on being empty.</p>
     *  <p>Because the interface
     *  {@link Enumeration}
     *  does not provide an API for the check on emptiness
     *  ({@link Enumeration#hasMoreElements() hasMoreElements()}
     *  will return {@false} after all elements have been taken from
     *  the {@code Enumeration} instance), the result for arguments of this
     *  type has to be taken with caution.</p>
     *  <p>For instances of
     *  {@link Stream},
     *  the method
     *  {@link Stream#findAny()}
     *  is used to determine if the stream has elements. Using
     *  {@link Stream#count() count()}
     *  may have negative impact on performance if the argument has a large
     *  amount of elements.</p>
     *
     *  @param  <T> The type of the argument to check.
     *  @param  a   The argument to check; may be {@null}.
     *  @param  name    The name of the argument; this is used for the error
     *      message.
     *  @return The argument if it is not {@null}.
     *  @throws NullPointerException   {@code name} or {@code a} is
     *      {@null}.
     *  @throws IllegalArgumentException   {@code name} or {@code a} is empty.
     */
    @SuppressWarnings( {"ProhibitedExceptionThrown", "OverlyComplexMethod"} )
    @API( status = STABLE, since = "0.0.5" )
    public static final <T> T requireNotEmptyArgument( final T a, final String name )
    {
        if( isNull( name ) )
        {
            throw new NullPointerException( "name is null" );
        }
        else if( name.isEmpty() )
        {
            throw new IllegalArgumentException( "name is empty" );
        }

        //---* Check for null *------------------------------------------------
        if( isNull( a ) )
        {
            throw new NullPointerException( format( "Argument '%s' is null", name ) );
        }

        //---* Check the type *------------------------------------------------
        //noinspection IfStatementWithTooManyBranches
        if( a instanceof final CharSequence charSequence )
        {
            if( charSequence.isEmpty() )
            {
                throw new IllegalArgumentException( format( "Argument '%s' is empty", name ) );
            }
        }
        else if( a.getClass().isArray() )
        {
            if( Array.getLength( a ) == 0 )
            {
                throw new IllegalArgumentException( format( "Argument '%s' is empty", name ) );
            }
        }
        else if( a instanceof final Collection<?> collection )
        {
            if( collection.isEmpty() )
            {
                throw new IllegalArgumentException( format( "Argument '%s' is empty", name ) );
            }
        }
        else if( a instanceof final Map<?,?> map )
        {
            if( map.isEmpty() )
            {
                throw new IllegalArgumentException( format( "Argument '%s' is empty", name ) );
            }
        }
        else if( a instanceof final Enumeration<?> enumeration )
        {
            if( !enumeration.hasMoreElements() )
            {
                throw new IllegalArgumentException( format( "Argument '%s' is empty", name ) );
            }
        }
        else if( a instanceof final Stream<?> stream )
        {
            final var any = stream.findAny();
            if( any.isEmpty() )
            {
                throw new IllegalArgumentException( format( "Argument '%s' is empty", name ) );
            }
        }

        //---* Done *----------------------------------------------------------
        return a;
    }   //  requireNotEmptyArgument()

    /**
     *  <p>{@summary Tests the fields on the given instances on equal.}</p>
     *
     *  @param  lhs The left-hand object.
     *  @param  rhs The right-hand object.
     *  @param  testClass   The class that defines the details.
     *  @param  useTransients   {@true} if to test transient fields
     *      also, {@false} otherwise.
     *  @param  excludeFields   Set of field names to exclude from testing.
     *  @return {@true} if all relevant fields are equal,
     *      {@false} otherwise.
     */
    @SuppressWarnings( {"OverlyComplexBooleanExpression", "BooleanMethodNameMustStartWithQuestion"} )
    private static boolean testReflective( final Object lhs, final Object rhs, final Class<?> testClass, final boolean useTransients, final Collection<String> excludeFields )
    {
        final var fields = testClass.getDeclaredFields();
        setAccessible( fields, true );
        var retValue = true;
        for( var i = 0; (i < fields.length) && retValue; ++i )
        {
            final var field = fields [i];
            final var modifiers = field.getModifiers();
            if( !excludeFields.contains( field.getName() )
                && (field.getName().indexOf( '$' ) == -1)
                && (useTransients || !isTransient( modifiers ))
                && (!isStatic( modifiers )) )
            {
                try
                {
                    retValue = deepEquals( field.get( lhs ), field.get( rhs ) );
                }
                catch( final IllegalAccessException e )
                {
                    /*
                     * This can't happen. We would get a SecurityException
                     * instead. But we prefer to throw a runtime exception in
                     * case the impossible happens, instead of silently
                     * swallowing it.
                     */
                    throw new InternalError( "Unexpected IllegalAccessException", e );
                }
            }
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  testReflective()

    /**
     *  <p>{@summary Converts the given argument {@code object} into a
     *  {@link String},
     *  usually by calling its
     *  {@link Object#toString() toString()}
     *  method.} If the value of the argument is {@null}, the text
     *  &quot;null&quot; will be returned instead. Arrays will be
     *  converted to a string through calling the respective {@code toString()}
     *  method from
     *  {@link Arrays}
     *  (this distinguishes this implementation from
     *  {link java.util.Objects#toString(Object, String)}).
     *  Values of type
     *  {@link Date} or
     *  {@link Calendar}
     *  will be translated based on the default locale - whatever that is.</p>
     *
     *  @param  object  The object; may be {@null}.
     *  @return The object's string representation.
     *
     *  @see java.util.Arrays#toString(boolean[])
     *  @see java.util.Arrays#toString(byte[])
     *  @see java.util.Arrays#toString(char[])
     *  @see java.util.Arrays#toString(double[])
     *  @see java.util.Arrays#toString(float[])
     *  @see java.util.Arrays#toString(int[])
     *  @see java.util.Arrays#toString(long[])
     *  @see java.util.Arrays#toString(Object[])
     *  @see java.util.Arrays#toString(short[])
     *  @see java.util.Arrays#deepToString(Object[])
     *  @see java.util.Locale#getDefault()
     *  @see #NULL_STRING
     */
    @API( status = STABLE, since = "0.0.5" )
    public static final String toString( final Object object )
    {
        return toString( object, NULL_STRING );
    }   //  toString()

    /**
     *  <p>{@summary Converts the given argument {@code object} into a
     *  {@link String},
     *  usually by calling its
     *  {@link Object#toString() toString()}
     *  method.} If the value of the argument is {@null}, the text
     *  provided as the {@code nullDefault} argument will be returned instead.
     *  Arrays will be converted to a string through calling the respective
     *  {@code toString()} method from
     *  {@link Arrays}
     *  (this distinguishes this implementation from
     *  {link java.util.Objects#toString(Object, String)}).
     *  Values of type
     *  {@link Date} or
     *  {@link Calendar}
     *  will be translated based on the default locale - whatever that is.</p>
     *
     *  @param  object  The object; may be {@null}.
     *  @param  nullDefault The text that should be returned if {@code object}
     *      is {@null}.
     *  @return The object's string representation.
     *
     *  @see java.util.Arrays#toString(boolean[])
     *  @see java.util.Arrays#toString(byte[])
     *  @see java.util.Arrays#toString(char[])
     *  @see java.util.Arrays#toString(double[])
     *  @see java.util.Arrays#toString(float[])
     *  @see java.util.Arrays#toString(int[])
     *  @see java.util.Arrays#toString(long[])
     *  @see java.util.Arrays#toString(Object[])
     *  @see java.util.Arrays#toString(short[])
     *  @see java.util.Arrays#deepToString(Object[])
     *  @see java.util.Locale#getDefault()
     */
    @SuppressWarnings( {"IfStatementWithTooManyBranches", "ChainOfInstanceofChecks", "OverlyComplexMethod"} )
    @API( status = STABLE, since = "0.0.5" )
    public static final String toString( final Object object, final String nullDefault )
    {
        var retValue = requireNonNullArgument( nullDefault, "nullDefault" );
        if( nonNull( object ) )
        {
            final var objectClass = object.getClass();
            if( objectClass.isArray() )
            {
                if( objectClass == byte [].class )
                {
                    retValue = Arrays.toString( (byte []) object );
                }
                else if( objectClass == short [].class )
                {
                    retValue = Arrays.toString( (short []) object );
                }
                else if( objectClass == int [].class )
                {
                    retValue = Arrays.toString( (int []) object );
                }
                else if( objectClass == long [].class )
                {
                    retValue = Arrays.toString( (long []) object );
                }
                else if( objectClass == char [].class )
                {
                    retValue = Arrays.toString( (char []) object );
                }
                else if( objectClass == float [].class )
                {
                    retValue = Arrays.toString( (float []) object );
                }
                else if( objectClass == double [].class )
                {
                    retValue = Arrays.toString( (double []) object );
                }
                else if( objectClass == boolean [].class )
                {
                    retValue = Arrays.toString( (boolean []) object );
                }
                else
                {
                    retValue = deepToString( (Object []) object );
                }
            }
            else
            {
                retValue = object.toString();
            }
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  toString()
}
//  class TestUtils

/*
 *  End of File
 */